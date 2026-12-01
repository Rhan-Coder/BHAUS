import { useState } from "react";
import Sidebar from "./Sidebar";
import TeamDashboard from "./TeamDashboard";

export default function MainContent({ user }) {
  const [page, setPage] = useState("home");
  return (
    <main className="main">
      <Sidebar user={user} page={page} onSelect={setPage} />
      <TeamDashboard user={user} page={page} />
    </main>
  );
}
