export default function TeamCard({ title, count, children }) {
  return (
    <div className="card">
      <div className="card-head"><h3>{title}</h3><span className="count">{count}</span></div>
      {children}
    </div>
  );
}
