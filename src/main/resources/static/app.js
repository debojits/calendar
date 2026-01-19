let calendarData = null;
let selectedDate = new Date(); // today

function formatLocalDate(date) {
  const y = date.getFullYear();
  const m = String(date.getMonth() + 1).padStart(2, "0");
  const d = String(date.getDate()).padStart(2, "0");
  return `${y}-${m}-${d}`;
}

async function fetchData() {
  const res = await fetch("/api/calendar/rolling");
  calendarData = await res.json();
}

function getHolidaysForDate(dateStr) {
  const day = calendarData.days.find(d => d.date === dateStr);
  return day ? day.holidays : [];
}

function render() {
  const monthTitle = document.getElementById("monthTitle");
  const calendar = document.getElementById("calendar");

  const year = selectedDate.getFullYear();
  const month = selectedDate.getMonth();

  const firstDay = new Date(year, month, 1);
  const lastDay = new Date(year, month + 1, 0);

  monthTitle.textContent =
    `${firstDay.toLocaleString("default", { month: "long" })} ${year}`;

  const startWeekDay = firstDay.getDay(); // 0=Sun, 1=Mon...

  let html = "<table><tr>";
  const days = ["Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"];
  days.forEach(d => html += `<th>${d}</th>`);
  html += "</tr><tr>";

  // ✨ ADD BLANK CELLS for alignment
  for (let i = 0; i < startWeekDay; i++) {
    html += "<td></td>";
  }

  // Add days
  for (let day = 1; day <= lastDay.getDate(); day++) {
    const date = new Date(year, month, day);
    const dateStr = formatLocalDate(date);

    const holidays = getHolidaysForDate(dateStr);
    const isToday = dateStr === formatLocalDate(new Date());

    const holidayHtml = holidays
      .map(h => `<div class="holiday">${h.name}</div>`)
      .join("");

    html += `<td class="${isToday ? "today" : ""}">
               <div><b>${day}</b></div>
               ${holidayHtml}
             </td>`;

    // new row after Saturday
    if (date.getDay() === 6 && day !== lastDay.getDate()) {
      html += "</tr><tr>";
    }
  }

  // Fill last row
  const endWeekDay = lastDay.getDay();
  for (let i = endWeekDay + 1; i <= 6; i++) {
    html += "<td></td>";
  }

  html += "</tr></table>";
  calendar.innerHTML = html;
}

async function init() {
  await fetchData();
  render();

  document.getElementById("prevBtn").onclick = () => {
    selectedDate.setMonth(selectedDate.getMonth() - 1);
    render();
  };

  document.getElementById("nextBtn").onclick = () => {
    selectedDate.setMonth(selectedDate.getMonth() + 1);
    render();
  };
}

// ✅ Ensure DOM is loaded before running JS
document.addEventListener("DOMContentLoaded", init);
