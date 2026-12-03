import RequestRow from "./RequestRow";

export default function RowList({ type, items, isAdmin, act }) {
  if (!items.length) {
    const label = type === "payments" ? "payments" : `${type} requests`;
    return (
      <div className="empty" role="status">
        <span className="empty-mark" aria-hidden="true">✓</span>
        <span>No {label} in this list yet.</span>
      </div>
    );
  }
  return (
    <ul className="list">
      {items.map((it) => <RequestRow key={it.id} type={type} item={it} isAdmin={isAdmin} act={act} />)}
    </ul>
  );
}
