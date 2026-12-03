import { useEffect, useState } from "react";
import { apiBlob } from "./api";

const t12 = (t) => {
  const [h, m] = t.split(":");
  return `${(+h % 12) || 12}:${m} ${+h >= 12 ? "PM" : "AM"}`;
};
const peso = (n) => "₱" + Number(n).toLocaleString("en-PH", { minimumFractionDigits: 2 });

export default function RequestRow({ type, item, isAdmin, act }) {
  const [remarks, setRemarks] = useState("");
  const [method, setMethod] = useState("Cash");
  const [receipt, setReceipt] = useState(null);
  const [receiptUrl, setReceiptUrl] = useState("");
  const [showReceipt, setShowReceipt] = useState(false);
  const [err, setErr] = useState("");
  const run = async (path, body, requestMethod) => {
    try {
      setErr("");
      await act(path, body, requestMethod);
      if (requestMethod === "POST" && path.endsWith("/submit")) setReceipt(null);
    } catch (e) {
      setErr(e.message);
    }
  };
  useEffect(() => () => {
    if (receiptUrl) URL.revokeObjectURL(receiptUrl);
  }, [receiptUrl]);
  const toggleReceipt = async () => {
    if (showReceipt) {
      setShowReceipt(false);
      return;
    }
    if (receiptUrl) {
      setShowReceipt(true);
      return;
    }
    try {
      setErr("");
      const blob = await apiBlob(`/payments/${item.id}/receipt`);
      setReceiptUrl(URL.createObjectURL(blob));
      setShowReceipt(true);
    } catch (e) {
      setErr(e.message);
    }
  };
  const status = (s) => run(`${item.id}/status`, { status: s, remarks });
  const who = isAdmin && `${item.tenant_name} · Room ${item.room_no}`;

  let title, lines;
  if (type === "maintenance") {
    title = item.title;
    lines = [`${item.category} · ${item.priority} urgency`, item.description, who, `Sent ${item.created_at.slice(0, 16)}`];
  } else if (type === "visitor") {
    title = `${item.visitor_name} (${item.num_guests} guest${item.num_guests > 1 ? "s" : ""})`;
    lines = [`📅 ${item.visit_date} · ${t12(item.time_in)} – ${t12(item.time_out)}`, `Purpose: ${item.purpose}`, who];
  } else {
    title = item.description;
    lines = [`${peso(item.amount)} · Due ${item.due_date}`, who,
      item.status === "Pending Verification" && (isAdmin
        ? `Submitted via ${item.method}. Verify receipt before changing the status.`
        : `Submitted via ${item.method}. Awaiting owner verification.`),
      item.status === "Paid" && `Paid ${item.paid_at.slice(0, 10)} via ${item.method}`];
  }
  if (item.admin_remarks) lines.push(`Admin: ${item.admin_remarks}`);

  let actions = null;
  if (type === "payments") {
    if (isAdmin && item.status === "Pending Verification") {
      actions = (
        <>
          <button className="btn ok" onClick={() => run(`${item.id}/pay`, { method: item.method })}>
            Mark as Paid
          </button>
          <button className="btn no" onClick={() => run(`${item.id}/reject`, {})}>
            Not Yet Paid
          </button>
        </>
      );
    } else if (item.status === "Unpaid")
      actions = isAdmin ? (
        <>
          <select value={method} onChange={(e) => setMethod(e.target.value)}>
            <option>Cash</option><option>GCash</option>
          </select>
          <button className="btn ok" onClick={() => run(`${item.id}/pay`, { method })}>
            Mark paid
          </button>
        </>
      ) : (
        <div className="payment-submit">
          <select
            aria-label="Payment method"
            value={method}
            onChange={(e) => {
              setMethod(e.target.value);
              setReceipt(null);
            }}
          >
            <option>Cash</option><option>GCash</option>
          </select>
          <label className="receipt-upload">
            {method === "GCash"
              ? "GCash receipt screenshot (PNG/JPEG, max 5 MB)"
              : "Photo of owners' written receipt (PNG/JPEG, max 5 MB)"}
            <input
              key={`${item.status}-${method}`}
              type="file"
              accept="image/png,image/jpeg"
              onChange={(e) => setReceipt(e.target.files?.[0] || null)}
            />
          </label>
          <button
            className="btn pri"
            disabled={!receipt}
            onClick={() => {
              const form = new FormData();
              form.append("method", method);
              form.append("receipt", receipt);
              run(`${item.id}/submit`, form, "POST");
            }}
          >
            Submit for verification
          </button>
        </div>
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
        {showReceipt && receiptUrl && (
          <img className="receipt-preview" src={receiptUrl} alt="Uploaded payment receipt" />
        )}
      </div>
      <div className="side">
        <span className={"badge " + item.status.toLowerCase().replace(/\s+/g, "-")}>{item.status}</span>
        {type === "payments" && item.has_receipt && (
          <button className="btn btn-quiet" onClick={toggleReceipt}>
            {showReceipt ? "Hide receipt" : "View receipt"}
          </button>
        )}
        <div className="actions">{actions}</div>
      </div>
    </li>
  );
}
