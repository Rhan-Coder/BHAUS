export default function Visitorbtn({ active, onClick, hasUnreadUpdate }) {
  return (
    <button
      className={"nav-btn " + (active ? "active" : "")}
      onClick={onClick}
      aria-label={hasUnreadUpdate ? "Visitor, unread request update" : undefined}
      title={hasUnreadUpdate ? "Unread request update" : undefined}
    >
      <span>🚪</span> Visitor
      {hasUnreadUpdate && <span className="nav-indicator" aria-hidden="true" />}
    </button>
  );
}
