import { useEffect, useRef, useState } from "react";
import { api } from "./api";
import Sidebar from "./Sidebar";
import TeamDashboard from "./TeamDashboard";

const REQUEST_TYPES = ["maintenance", "visitor", "payments"];
const PAGE_REQUEST_TYPE = {
  maintenance: "maintenance",
  visitor: "visitor",
  payment: "payments",
};
const POLL_INTERVAL = 30_000;

function createSnapshot(items) {
  return Object.fromEntries(items.map((item) => [
    String(item.id),
    JSON.stringify([
      item.status,
      item.admin_remarks ?? item.adminRemarks ?? null,
      item.method ?? null,
      item.paid_at ?? item.paidAt ?? null,
    ]),
  ]));
}

function snapshotChanged(previous, current) {
  const previousIds = Object.keys(previous);
  const currentIds = Object.keys(current);
  return previousIds.length !== currentIds.length ||
    currentIds.some((id) => previous[id] !== current[id]);
}

function readSeenSnapshots(key) {
  const saved = localStorage.getItem(key);
  if (!saved) return null;
  const parsed = JSON.parse(saved);
  if (!parsed || typeof parsed !== "object" || Array.isArray(parsed)) {
    throw new Error("Saved request notification data is invalid.");
  }
  return parsed;
}

export default function MainContent({ user }) {
  const [page, setPage] = useState("home");
  const [unreadUpdates, setUnreadUpdates] = useState({
    maintenance: false,
    visitor: false,
    payments: false,
  });
  const [notificationError, setNotificationError] = useState("");
  const activePage = useRef(page);
  activePage.current = page;
  const storageKey = `bhaus.request-seen.v1.${user.role}.${user.id ?? user.username}`;

  useEffect(() => {
    let stopped = false;
    let timer;

    const checkForUpdates = async () => {
      try {
        const lists = await Promise.all(REQUEST_TYPES.map((type) => api(`/${type}`)));
        if (stopped) return;

        const current = Object.fromEntries(
          REQUEST_TYPES.map((type, index) => [type, createSnapshot(lists[index])])
        );
        const seen = readSeenSnapshots(storageKey);
        const nextSeen = { ...(seen || {}) };
        const nextUnread = {};
        const activeType = PAGE_REQUEST_TYPE[activePage.current];
        let shouldSave = !seen;

        REQUEST_TYPES.forEach((type) => {
          const previous = seen?.[type];
          const hasPrevious = previous && typeof previous === "object" && !Array.isArray(previous);

          if (!hasPrevious || activeType === type) {
            nextSeen[type] = current[type];
            nextUnread[type] = false;
            if (!hasPrevious || snapshotChanged(previous, current[type])) shouldSave = true;
          } else {
            nextUnread[type] = snapshotChanged(previous, current[type]);
          }
        });

        if (shouldSave) localStorage.setItem(storageKey, JSON.stringify(nextSeen));
        setUnreadUpdates(nextUnread);
        setNotificationError("");
      } catch (error) {
        console.error("Unable to check for request updates.", error);
        setNotificationError(error instanceof Error ? error.message : "Unable to check for request updates.");
      } finally {
        if (!stopped) timer = window.setTimeout(checkForUpdates, POLL_INTERVAL);
      }
    };

    checkForUpdates();
    return () => {
      stopped = true;
      window.clearTimeout(timer);
    };
  }, [storageKey]);

  const markSeen = async (type) => {
    try {
      const current = createSnapshot(await api(`/${type}`));
      const seen = readSeenSnapshots(storageKey) || {};
      localStorage.setItem(storageKey, JSON.stringify({ ...seen, [type]: current }));
      setUnreadUpdates((previous) => ({ ...previous, [type]: false }));
      setNotificationError("");
    } catch (error) {
      console.error("Unable to mark request updates as seen.", error);
      setNotificationError(error instanceof Error ? error.message : "Unable to mark request updates as seen.");
    }
  };

  const selectPage = (nextPage) => {
    const type = PAGE_REQUEST_TYPE[nextPage];
    if (type) void markSeen(type);
    setPage(nextPage);
  };

  return (
    <main className="main">
      <Sidebar user={user} page={page} onSelect={selectPage} unreadUpdates={unreadUpdates} />
      <TeamDashboard user={user} page={page} notificationError={notificationError} />
    </main>
  );
}
