import RequestRow from "./RequestRow";

export default function RowList({ type, items, isAdmin, act }) {
  if (!items.length) return <p className="empty">Nothing here yet.</p>;
  return (
    <ul className="list">
      {items.map((it) => <RequestRow key={it.id} type={type} item={it} isAdmin={isAdmin} act={act} />)}
    </ul>
  );
}
