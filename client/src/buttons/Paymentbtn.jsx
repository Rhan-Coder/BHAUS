export default function Paymentbtn({ active, onClick }) {
  return (
    <button className={"nav-btn " + (active ? "active" : "")} onClick={onClick}>
      <span>💳</span> Payment
    </button>
  );
}
