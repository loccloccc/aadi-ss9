import { useEffect, useRef, useState } from "react";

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
    loadStays(petNameFilter, status);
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
            loadStays(petNameFilter, statusFilter);
          }}
        >
          <input
            placeholder="Tìm theo tên thú cưng..."
            value={petNameFilter}
            onChange={(event) => setPetNameFilter(event.target.value)}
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
              </tr>
            </thead>
            <tbody>
              {loadingStays ? (
                <tr><td colSpan="10" className="table-message">Đang tải dữ liệu...</td></tr>
              ) : stays.length === 0 ? (
                <tr><td colSpan="10" className="table-message">Không có đơn lưu trú phù hợp.</td></tr>
              ) : (
                stays.map((stay) => (
                  <tr key={stay.id ?? `${stay.petName}-${stay.checkInDate}`}>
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
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
