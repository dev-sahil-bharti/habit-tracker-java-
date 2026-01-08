const API_BASE = "/api/habits";

let habits = [];
let selectedHabitId = null;
let completedDates = new Set();
let currentMonth = new Date().getMonth();
let currentYear = new Date().getFullYear();

const habitListEl = document.getElementById("habitList");
const habitNameEl = document.getElementById("habitName");
const habitDescriptionEl = document.getElementById("habitDescription");
const addHabitBtn = document.getElementById("addHabitBtn");
const selectedHabitTitleEl = document.getElementById("selectedHabitTitle");
const streakEl = document.getElementById("currentStreak");
const calendarEl = document.getElementById("calendar");
const monthLabelEl = document.getElementById("monthLabel");
const prevMonthBtn = document.getElementById("prevMonth");
const nextMonthBtn = document.getElementById("nextMonth");

async function fetchHabits() {
    const res = await fetch(API_BASE);
    habits = await res.json();
    renderHabitList();
}

function renderHabitList() {
    habitListEl.innerHTML = "";
    habits.forEach(habit => {
        const li = document.createElement("li");
        li.className = "habit-item";

        const nameSpan = document.createElement("span");
        nameSpan.textContent = habit.name;

        nameSpan.onclick = () => selectHabit(habit.id, habit.name);

        const delBtn = document.createElement("button");
        delBtn.textContent = "Delete";
        delBtn.onclick = async (e) => {
            e.stopPropagation();
            await deleteHabit(habit.id);
        };

        li.appendChild(nameSpan);
        li.appendChild(delBtn);
        habitListEl.appendChild(li);
    });
}

async function deleteHabit(id) {
    await fetch(`${API_BASE}/${id}`, { method: "DELETE" });
    if (selectedHabitId === id) {
        selectedHabitId = null;
        selectedHabitTitleEl.textContent = "Select a habit";
        streakEl.textContent = "0";
        completedDates = new Set();
        renderCalendar();
    }
    fetchHabits();
}

addHabitBtn.addEventListener("click", async () => {
    const name = habitNameEl.value.trim();
    const description = habitDescriptionEl.value.trim();

    if (!name) {
        alert("Please enter a habit name");
        return;
    }

    await fetch(API_BASE, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ name, description })
    });

    habitNameEl.value = "";
    habitDescriptionEl.value = "";
    fetchHabits();
});

async function selectHabit(id, name) {
    selectedHabitId = id;
    selectedHabitTitleEl.textContent = name;
    await loadCompletedDates();
    await loadStreak();
    renderCalendar();
}

async function loadCompletedDates() {
    if (!selectedHabitId) return;
    const res = await fetch(`${API_BASE}/${selectedHabitId}/dates`);
    const dates = await res.json();
    completedDates = new Set(dates);
}

async function loadStreak() {
    if (!selectedHabitId) {
        streakEl.textContent = "0";
        return;
    }
    const res = await fetch(`${API_BASE}/${selectedHabitId}/streak`);
    const data = await res.json();
    streakEl.textContent = data.streak;
}

function renderCalendar() {
    calendarEl.innerHTML = "";

    const monthNames = [
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    ];
    monthLabelEl.textContent = `${monthNames[currentMonth]} ${currentYear}`;

    const weekdays = ["Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"];
    weekdays.forEach(day => {
        const headerCell = document.createElement("div");
        headerCell.className = "calendar-day header";
        headerCell.textContent = day;
        calendarEl.appendChild(headerCell);
    });

    const firstDay = new Date(currentYear, currentMonth, 1).getDay();
    const daysInMonth = new Date(currentYear, currentMonth + 1, 0).getDate();

    for (let i = 0; i < firstDay; i++) {
        const emptyCell = document.createElement("div");
        emptyCell.className = "calendar-day";
        emptyCell.style.visibility = "hidden";
        calendarEl.appendChild(emptyCell);
    }

    const today = new Date();
    const todayStr = today.toISOString().split("T")[0];

    for (let date = 1; date <= daysInMonth; date++) {
        const cell = document.createElement("div");
        cell.className = "calendar-day";
        cell.textContent = date;

        const cellDate = new Date(currentYear, currentMonth, date);
        const isoDate = cellDate.toISOString().split("T")[0];

        if (completedDates.has(isoDate)) {
            cell.classList.add("completed");
        }

        if (isoDate === todayStr) {
            cell.classList.add("today");
        }

        cell.onclick = () => toggleDate(isoDate, cell);

        calendarEl.appendChild(cell);
    }
}

async function toggleDate(isoDate, cell) {
    if (!selectedHabitId) {
        alert("Select a habit first.");
        return;
    }

    const res = await fetch(`${API_BASE}/${selectedHabitId}/toggle?date=${isoDate}`, {
        method: "POST"
    });
    const data = await res.json();

    if (data.completed) {
        completedDates.add(isoDate);
        cell.classList.add("completed");
    } else {
        completedDates.delete(isoDate);
        cell.classList.remove("completed");
    }

    streakEl.textContent = data.currentStreak;
}

prevMonthBtn.addEventListener("click", () => {
    currentMonth--;
    if (currentMonth < 0) {
        currentMonth = 11;
        currentYear--;
    }
    renderCalendar();
});

nextMonthBtn.addEventListener("click", () => {
    currentMonth++;
    if (currentMonth > 11) {
        currentMonth = 0;
        currentYear++;
    }
    renderCalendar();
});

fetchHabits();
renderCalendar();
