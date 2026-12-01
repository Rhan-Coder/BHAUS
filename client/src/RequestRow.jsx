import { useState } from "react";

const t12 = (t) => {
  const [h, m] = t.split(":");
  return `${(+h % 12) || 12}:${m} ${+h >= 12 ? "PM" : "AM"}`;
};
const peso = (n) => "₱" + Number(n).toLocaleString("en-PH", { minimumFractionDigits: 2 });

export default function RequestRow({ type, item, isAdmin, act }) {
  const [remarks, setRemarks] = useState("");
  const [method, setMethod] = useState("Cash");
  const [err, setErr] = useState("");
  const run = async (path, body) => {
    try { setErr(""); await act(path, body); } catch (e) { setErr(e.message); }
  };
  const status = (s) => run(`${item.id}/status`, { status: s, remarks });
  const who = isAdmin && `${item.tenant_name} · Room ${item.room_no}`;

  let title, lines;
  if (type === "maintenance") {
    title = item.title;
    lines = [`${item.category} · ${item.priority} priority`, item.description, who, `Sent ${item.created_at.slice(0, 16)}`];
  } else if (type === "visitor") {
    title = `${item.visitor_name} (${item.num_guests} guest${item.num_guests > 1 ? "s" : ""})`;
    lines = [`📅 ${item.visit_date} · ${t12(item.time_in)} – ${t12(item.time_out)}`, `Purpose: ${item.purpose}`, who];
  } else {
    title = item.description;
    lines = [`${peso(item.amount)} · Due ${item.due_date}`, who,
      item.status === "Paid" && `Paid ${item.paid_at.slice(0, 10)} via ${item.method}`];
  }
  if (item.admin_remarks) lines.push(`Admin: ${item.admin_remarks}`);

  let actions = null;
  if (type === "payments") {
    if (item.status === "Unpaid")
      actions = (
        <>
          <select value={method} onChange={(e) => setMethod(e.target.value)}>
            <option>Cash</option><option>GCash</option>
          </select>
          <button className="btn ok" onClick={() => run(`${item.id}/pay`, { method })}>
            {isAdmin ? "Mark paid" : "Pay now"}
          </button>
        </>
      );
  } else if (isAdmin && item.status === "Pending") {
    actions = (
      <>
        <input className="remarks" placeholder="Remarks (optional)" value={remarks} onChange={(e) => setRemarks(e.target.value)} />
        <button className="btn ok" onClick={() => status(type === "maintenance" ? "Ongoing" : "Approved")}>Approve</button>
        <button className="btn no" onClick={() => status("Rejected")}>Reject</button>
      </>
    );
  } else if (isAdmin && type === "maintenance" && item.status === "Ongoing") {
    actions = <button className="btn pri" onClick={() => status("Done")}>Mark done</button>;
  } else if (!isAdmin && item.status === "Pending") {
    actions = <button className="btn" onClick={() => status("Cancelled")}>Cancel</button>;
  }

  return (
    <li>
      <div className="info">
        <strong>{title}</strong>
        {lines.filter(Boolean).map((l, i) => <small key={i}>{l}</small>)}
        {err && <small className="err">{err}</small>}
      </div>
      <div className="side">
        <span className={"badge " + item.status.toLowerCase()}>{item.status}</span>
        <div className="actions">{actions}</div>
      </div>
    </li>
  );
}
