import { Fragment, useEffect, useRef, useState } from "react";

const INITIAL_FORM = {
  petName: "",
  ownerName: "",
  kennelType: "SMALL",
  checkInDate: "",
  nights: 2,
};

async function readResponse(response) {
  const text = await response.text();
  let data = null;
  if (text) {
    try {
      data = JSON.parse(text);
    } catch {
      data = null;
    }
  }

  if (!response.ok) {
    const message =
      data?.error ||
      (response.status === 400
        ? "Dữ liệu không hợp lệ."
        : response.status === 409
          ? "Yêu cầu xung đột với dữ liệu lưu trú."
          : `Yêu cầu thất bại (HTTP ${response.status}).`);
    throw new Error(message);
  }
  return data;
}

async function apiFetch(path, options) {
  let response;
  try {
    response = await fetch(path, options);
  } catch {
    throw new Error("Không thể kết nối Backend tại cổng 8080.");
  }
  return readResponse(response);
}

function formatVnd(value) {
  const amount = Number(value);
  if (!Number.isFinite(amount)) return "0 ₫";
  return `${new Intl.NumberFormat("vi-VN").format(amount)} ₫`;
}

export default function App() {
  const [today, setToday] = useState("...");
  const [stays, setStays] = useState([]);
  const [form, setForm] = useState(INITIAL_FORM);
  const [statusFilter, setStatusFilter] = useState("");
  const [petNameFilter, setPetNameFilter] = useState("");
  const [banner, setBanner] = useState(null);
  const [loadingStays, setLoadingStays] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const staysRequestSequence = useRef(0);
  const latestPetNameFilter = useRef("");
  const latestStatusFilter = useRef("");
  const stayOperationsRef = useRef(new Set());
  const [stayOperations, setStayOperations] = useState({});
  const [rescheduleStayId, setRescheduleStayId] = useState(null);
  const [newCheckInDate, setNewCheckInDate] = useState("");
  const [historyStayId, setHistoryStayId] = useState(null);
  const [historyByStayId, setHistoryByStayId] = useState({});
  const [feeByStayId, setFeeByStayId] = useState({});
  const [completeStayId, setCompleteStayId] = useState(null);
  const [loyaltyCode, setLoyaltyCode] = useState("");
  const [completeResultByStayId, setCompleteResultByStayId] = useState({});
  const [reportDate, setReportDate] = useState("");
  const [reportData, setReportData] = useState(null);
  const [reportLoading, setReportLoading] = useState(false);
  const [reportError, setReportError] = useState("");
  const reportRequestSequence = useRef(0);

  function beginStayOperation(stayId, operation) {
    if (stayOperationsRef.current.has(stayId)) return false;
    stayOperationsRef.current.add(stayId);
    setStayOperations((current) => ({ ...current, [stayId]: operation }));
    return true;
  }

  function endStayOperation(stayId) {
    stayOperationsRef.current.delete(stayId);
    setStayOperations((current) => {
      const next = { ...current };
      delete next[stayId];
      return next;
    });
  }

  function refreshLatestStays() {
    return loadStays(latestPetNameFilter.current, latestStatusFilter.current);
  }

  async function loadStays(petName = "", status = "") {
    const requestSequence = ++staysRequestSequence.current;
    setLoadingStays(true);
    setBanner((current) => current?.type === "err" ? null : current);
    try {
      const params = new URLSearchParams();
      if (petName.trim()) params.set("petName", petName.trim());
      if (status) params.set("status", status);
      const suffix = params.toString() ? `?${params}` : "";
      const data = await apiFetch(`/api/stays${suffix}`);
      if (requestSequence !== staysRequestSequence.current) return;
      setStays(Array.isArray(data) ? data : []);
    } catch (error) {
      if (requestSequence !== staysRequestSequence.current) return;
      setStays([]);
      setBanner({ type: "err", text: error.message });
    } finally {
      if (requestSequence === staysRequestSequence.current) {
        setLoadingStays(false);
      }
    }
  }

  useEffect(() => {
    apiFetch("/api/health")
      .then((data) => {
        const systemToday = data?.today || "2026-12-20";
        setToday(systemToday);
        setReportDate((current) => current || systemToday);
        setForm((current) =>
          current.checkInDate ? current : { ...current, checkInDate: systemToday },
        );
      })
      .catch((error) => setBanner({ type: "err", text: error.message }));

    loadStays();
  }, []);

  async function handleSubmit(event) {
    event.preventDefault();
    setSubmitting(true);
    setBanner(null);
    try {
      await apiFetch("/api/stays", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          petName: form.petName,
          ownerName: form.ownerName,
          kennelType: form.kennelType,
          checkInDate: form.checkInDate,
          nights: Number(form.nights),
        }),
      });
      setBanner({ type: "ok", text: "Tạo đơn lưu trú thành công." });
      setForm({ ...INITIAL_FORM, checkInDate: today && today !== "..." ? today : "" });
      await loadStays(petNameFilter, statusFilter);
    } catch (error) {
      setBanner({ type: "err", text: error.message });
    } finally {
      setSubmitting(false);
    }
  }

  function handleStatusChange(status) {
    setStatusFilter(status);
    latestStatusFilter.current = status;
    loadStays(latestPetNameFilter.current, status);
  }

  async function handleCancel(stay) {
    if (!window.confirm(`Xác nhận hủy đơn lưu trú #${stay.id}?`)) return;
    if (!beginStayOperation(stay.id, "cancel")) return;
    setBanner(null);
    try {
      await apiFetch(`/api/stays/${stay.id}/cancel`, { method: "PUT" });
      setBanner({ type: "ok", text: `Đã hủy đơn lưu trú #${stay.id}.` });
      await refreshLatestStays();
    } catch (error) {
      setBanner({ type: "err", text: error.message });
    } finally {
      endStayOperation(stay.id);
    }
  }

  function openReschedule(stay) {
    if (stayOperationsRef.current.has(stay.id)) return;
    setCompleteStayId(null);
    setRescheduleStayId(stay.id);
    setNewCheckInDate("");
  }

  async function handleReschedule(event, stayId) {
    event.preventDefault();
    if (!beginStayOperation(stayId, "reschedule")) return;
    if (!newCheckInDate) {
      endStayOperation(stayId);
      setBanner({ type: "err", text: "Vui lòng chọn ngày nhận mới." });
      return;
    }
    setBanner(null);
    try {
      const data = await apiFetch(`/api/stays/${stayId}/reschedule`, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ newCheckInDate }),
      });
      const history = Array.isArray(data?.history) ? data.history : [];
      setHistoryByStayId((current) => ({ ...current, [stayId]: history }));
      setFeeByStayId((current) => ({
        ...current,
        [stayId]: data?.fee ?? null,
      }));
      setHistoryStayId(stayId);
      setRescheduleStayId(null);
      setBanner({
        type: "ok",
        text: `Đổi lịch thành công. Phí lần đổi: ${formatVnd(data?.fee)}.`,
      });
      await refreshLatestStays();
    } catch (error) {
      setBanner({ type: "err", text: error.message });
    } finally {
      endStayOperation(stayId);
    }
  }

  function openComplete(stay) {
    if (stayOperationsRef.current.has(stay.id)) return;
    setRescheduleStayId(null);
    setCompleteStayId(stay.id);
    setLoyaltyCode("");
  }

  async function handleComplete(event, stayId) {
    event.preventDefault();
    if (!beginStayOperation(stayId, "complete")) return;
    setBanner(null);
    try {
      const code = loyaltyCode.trim();
      const body = code ? { loyaltyCode: code } : {};
      const data = await apiFetch(`/api/stays/${stayId}/complete`, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(body),
      });
      setCompleteResultByStayId((current) => ({ ...current, [stayId]: data }));
      setCompleteStayId(null);
      setBanner({ type: "ok", text: `Đã hoàn tất đơn lưu trú #${stayId}.` });
      await refreshLatestStays();
    } catch (error) {
      setBanner({ type: "err", text: error.message });
    } finally {
      endStayOperation(stayId);
    }
  }

  async function loadReport() {
    if (!reportDate) {
      setReportError("Vui lòng chọn ngày báo cáo.");
      setReportData(null);
      return;
    }
    const requestSequence = ++reportRequestSequence.current;
    setReportLoading(true);
    setReportError("");
    setReportData(null);
    try {
      const data = await apiFetch(
        `/api/stays/report?date=${encodeURIComponent(reportDate)}`,
      );
      if (requestSequence !== reportRequestSequence.current) return;
      setReportData(data);
    } catch (error) {
      if (requestSequence !== reportRequestSequence.current) return;
      setReportData(null);
      setReportError(error.message);
    } finally {
      if (requestSequence === reportRequestSequence.current) {
        setReportLoading(false);
      }
    }
  }

  return (
    <div>
      <h1>PawCare - Quản lý lịch lưu trú thú cưng</h1>
      <div className="meta">Ngày hệ thống (TODAY): {today}</div>

      {banner && <div className={`banner ${banner.type}`}>{banner.text}</div>}

      <div className="card">
        <h3>Tạo đơn lưu trú mới</h3>
        <form className="form-grid" onSubmit={handleSubmit}>
          <input
            placeholder="Tên thú cưng"
            value={form.petName}
            onChange={(event) => setForm({ ...form, petName: event.target.value })}
            required
          />
          <input
            placeholder="Tên chủ nuôi"
            value={form.ownerName}
            onChange={(event) => setForm({ ...form, ownerName: event.target.value })}
            required
          />
          <select
            value={form.kennelType}
            onChange={(event) => setForm({ ...form, kennelType: event.target.value })}
          >
            <option value="SMALL">Chuồng SMALL (200.000/đêm)</option>
            <option value="LARGE">Chuồng LARGE (250.000/đêm)</option>
          </select>
          <input
            type="date"
            value={form.checkInDate}
            onChange={(event) => setForm({ ...form, checkInDate: event.target.value })}
            required
          />
          <input
            type="number"
            min="1"
            max="30"
            value={form.nights}
            onChange={(event) => setForm({ ...form, nights: event.target.value })}
            required
          />
          <button type="submit" disabled={submitting}>
            {submitting ? "Đang tạo..." : "Đặt lịch"}
          </button>
        </form>
      </div>

      <div className="card">
        <h3>Danh sách đơn lưu trú</h3>
        <form
          className="filter-row"
          onSubmit={(event) => {
            event.preventDefault();
            latestPetNameFilter.current = petNameFilter;
            latestStatusFilter.current = statusFilter;
            loadStays(petNameFilter, statusFilter);
          }}
        >
          <input
            placeholder="Tìm theo tên thú cưng..."
            value={petNameFilter}
            onChange={(event) => {
              setPetNameFilter(event.target.value);
              latestPetNameFilter.current = event.target.value;
            }}
          />
          <select value={statusFilter} onChange={(event) => handleStatusChange(event.target.value)}>
            <option value="">Tất cả trạng thái</option>
            <option value="BOOKED">BOOKED</option>
            <option value="CANCELLED">CANCELLED</option>
            <option value="COMPLETED">COMPLETED</option>
          </select>
          <button type="submit">Lọc</button>
        </form>

        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Thú cưng</th>
                <th>Chủ nuôi</th>
                <th>Chuồng</th>
                <th>Ngày nhận</th>
                <th>Số đêm</th>
                <th>Tổng tiền</th>
                <th>Phí đổi</th>
                <th>Số lần đổi</th>
                <th>Trạng thái</th>
                <th>Thao tác</th>
              </tr>
            </thead>
            <tbody>
              {loadingStays ? (
                <tr><td colSpan="11" className="table-message">Đang tải dữ liệu...</td></tr>
              ) : stays.length === 0 ? (
                <tr><td colSpan="11" className="table-message">Không có đơn lưu trú phù hợp.</td></tr>
              ) : (
                stays.map((stay) => (
                  <Fragment key={stay.id ?? `${stay.petName}-${stay.checkInDate}`}>
                    <tr>
                      <td>{stay.id ?? "-"}</td>
                      <td>{stay.petName ?? "-"}</td>
                      <td>{stay.ownerName ?? "-"}</td>
                      <td>{stay.kennelType ?? "-"}</td>
                      <td>{stay.checkInDate ?? "-"}</td>
                      <td>{stay.nights ?? "-"}</td>
                      <td>{formatVnd(stay.totalPrice)}</td>
                      <td>{formatVnd(stay.totalFee)}</td>
                      <td>{stay.rescheduleCount ?? 0}</td>
                      <td><span className={`status ${String(stay.status || "").toLowerCase()}`}>{stay.status ?? "-"}</span></td>
                      <td>
                        {stay.status === "BOOKED" ? (
                          <div className="action-buttons">
                            <button
                              type="button"
                              className="secondary"
                              onClick={() => handleCancel(stay)}
                              disabled={Boolean(stayOperations[stay.id])}
                            >
                              {stayOperations[stay.id] === "cancel" ? "Đang hủy..." : "Hủy"}
                            </button>
                            <button
                              type="button"
                              onClick={() => openReschedule(stay)}
                              disabled={(stay.rescheduleCount ?? 0) >= 2 || Boolean(stayOperations[stay.id])}
                            >
                              Đổi lịch
                            </button>
                            <button
                              type="button"
                              className="complete-button"
                              onClick={() => openComplete(stay)}
                              disabled={Boolean(stayOperations[stay.id])}
                            >
                              Hoàn tất
                            </button>
                          </div>
                        ) : (
                          <span>-</span>
                        )}
                        <button
                          type="button"
                          className="history-button"
                          onClick={() => setHistoryStayId(historyStayId === stay.id ? null : stay.id)}
                        >
                          Lịch sử
                        </button>
                      </td>
                    </tr>
                    {rescheduleStayId === stay.id && (
                      <tr>
                        <td colSpan="11">
                          <form
                            className="reschedule-inline"
                            onSubmit={(event) => handleReschedule(event, stay.id)}
                          >
                            <label htmlFor={`reschedule-${stay.id}`}>Ngày nhận mới</label>
                            <input
                              id={`reschedule-${stay.id}`}
                              type="date"
                              min={today !== "..." ? today : undefined}
                              value={newCheckInDate}
                              onChange={(event) => setNewCheckInDate(event.target.value)}
                              required
                            />
                            <button type="submit" disabled={stayOperations[stay.id] === "reschedule"}>
                              {stayOperations[stay.id] === "reschedule" ? "Đang đổi..." : "Xác nhận đổi lịch"}
                            </button>
                            <button
                              type="button"
                              className="secondary"
                              onClick={() => setRescheduleStayId(null)}
                              disabled={Boolean(stayOperations[stay.id])}
                            >
                              Hủy
                            </button>
                          </form>
                        </td>
                      </tr>
                    )}
                    {completeStayId === stay.id && (
                      <tr>
                        <td colSpan="11">
                          <form
                            className="complete-inline"
                            onSubmit={(event) => handleComplete(event, stay.id)}
                          >
                            <label htmlFor={`loyalty-${stay.id}`}>Mã giảm giá (không bắt buộc)</label>
                            <input
                              id={`loyalty-${stay.id}`}
                              value={loyaltyCode}
                              onChange={(event) => setLoyaltyCode(event.target.value)}
                              placeholder="Ví dụ: PAW10"
                            />
                            <button type="submit" disabled={stayOperations[stay.id] === "complete"}>
                              {stayOperations[stay.id] === "complete" ? "Đang hoàn tất..." : "Xác nhận hoàn tất"}
                            </button>
                            <button
                              type="button"
                              className="secondary"
                              onClick={() => setCompleteStayId(null)}
                              disabled={Boolean(stayOperations[stay.id])}
                            >
                              Hủy
                            </button>
                          </form>
                        </td>
                      </tr>
                    )}
                    {completeResultByStayId[stay.id] && (
                      <tr>
                        <td colSpan="11">
                          <div className="completion-result">
                            <strong>Kết quả hoàn tất đơn #{stay.id}</strong>
                            <span>Tổng tiền: {formatVnd(completeResultByStayId[stay.id].totalPrice)}</span>
                            <span>Phí đổi: {formatVnd(completeResultByStayId[stay.id].totalFee)}</span>
                            <span>Giảm giá: {formatVnd(completeResultByStayId[stay.id].discount)}</span>
                            <span>Thành tiền: {formatVnd(completeResultByStayId[stay.id].finalAmount)}</span>
                          </div>
                        </td>
                      </tr>
                    )}
                  </Fragment>
                ))
              )}
            </tbody>
          </table>
        </div>

        {historyStayId !== null && (
          <div className="history-panel">
            <h4>Lịch sử đổi lịch đơn #{historyStayId}</h4>
            {feeByStayId[historyStayId] !== undefined && (
              <p className="history-fee">
                Phí đổi lịch lần gần nhất: {formatVnd(feeByStayId[historyStayId])}
              </p>
            )}
            {Array.isArray(historyByStayId[historyStayId]) &&
            historyByStayId[historyStayId].length > 0 ? (
              <div className="history-list">
                {historyByStayId[historyStayId].map((item, index) => (
                  <div className="history-item" key={`${item.oldDate}-${item.newDate}-${item.actionDate}-${index}`}>
                    <strong>
                      {item.oldDate ?? "-"} → {item.newDate ?? "-"}
                    </strong>
                    <span>Thông báo: {item.daysNotice ?? "-"} ngày</span>
                    <span>Phí: {formatVnd(item.fee)}</span>
                    <span>Ngày xử lý: {item.actionDate ?? "-"}</span>
                  </div>
                ))}
              </div>
            ) : (
              <p className="history-empty">
                Chưa có lịch sử đổi lịch được tải trong phiên hiện tại.
              </p>
            )}
          </div>
        )}
      </div>

      <div className="card report-card">
        <h3>Báo cáo doanh thu và công suất</h3>
        <div className="report-controls">
          <input
            type="date"
            value={reportDate}
            onChange={(event) => {
              setReportDate(event.target.value);
              reportRequestSequence.current += 1;
              setReportData(null);
              setReportError("");
              setReportLoading(false);
            }}
          />
          <button type="button" onClick={loadReport} disabled={reportLoading || !reportDate}>
            {reportLoading ? "Đang tải..." : "Xem báo cáo"}
          </button>
        </div>
        {reportLoading && <p className="report-message">Đang tải báo cáo...</p>}
        {!reportLoading && reportError && (
          <p className="report-message report-error">{reportError}</p>
        )}
        {!reportLoading && !reportError && !reportData && (
          <p className="report-message">Chưa có dữ liệu báo cáo cho ngày đã chọn.</p>
        )}
        {!reportLoading && !reportError && reportData && (
          <div className="report-content">
            <h4>Ngày báo cáo: {reportData.date ?? reportDate}</h4>
            <div className="capacity-grid">
              <div className="metric-card">
                <strong>SMALL</strong>
                <span>{reportData.smallUsedCapacity ?? 0} / 4 đã dùng</span>
                <span>{reportData.smallAvailableCapacity ?? 0} còn trống</span>
              </div>
              <div className="metric-card">
                <strong>LARGE</strong>
                <span>{reportData.largeUsedCapacity ?? 0} / 4 đã dùng</span>
                <span>{reportData.largeAvailableCapacity ?? 0} còn trống</span>
              </div>
            </div>
            <div className="report-metrics">
              <div><span>Số đơn hoàn tất</span><strong>{reportData.completedCount ?? 0}</strong></div>
              <div><span>Tổng totalPrice</span><strong>{formatVnd(reportData.grossTotalPrice)}</strong></div>
              <div><span>Tổng phí đổi</span><strong>{formatVnd(reportData.totalFee)}</strong></div>
              <div><span>Tổng giảm giá</span><strong>{formatVnd(reportData.totalDiscount)}</strong></div>
              <div><span>Doanh thu thực tế</span><strong>{formatVnd(reportData.finalAmountRevenue)}</strong></div>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
