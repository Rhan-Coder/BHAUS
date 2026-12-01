export default function Maintenancebtn({ active, onClick }) {
  return (
    <button className={"nav-btn " + (active ? "active" : "")} onClick={onClick}>
      <span>🛠️</span> Maintenance
    </button>
  );
}
