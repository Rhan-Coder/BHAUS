export default function Tenantsbtn({ active, onClick }) {
  return (
    <button className={"nav-btn " + (active ? "active" : "")} onClick={onClick}>
      <span>👥</span> Tenants
    </button>
  );
}
