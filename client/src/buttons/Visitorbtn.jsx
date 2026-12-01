export default function Visitorbtn({ active, onClick }) {
  return (
    <button className={"nav-btn " + (active ? "active" : "")} onClick={onClick}>
      <span>🚪</span> Visitor
    </button>
  );
}
