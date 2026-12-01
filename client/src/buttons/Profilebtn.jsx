export default function Profilebtn({ active, onClick }) {
  return (
    <button className={"nav-btn " + (active ? "active" : "")} onClick={onClick}>
      <span>👤</span> Profile
    </button>
  );
}
