const applicationForm = document.getElementById("applicationForm");
const applicationMessage = document.getElementById("applicationMessage");
const loginButton = document.getElementById("loginButton");
const logoutButton = document.getElementById("logoutButton");
const adminPanel = document.getElementById("adminPanel");
const loginMessage = document.getElementById("loginMessage");
const totalApplicants = document.getElementById("totalApplicants");
const popularPosition = document.getElementById("popularPosition");
const avgExperience = document.getElementById("avgExperience");
const recordsTableBody = document.querySelector("#recordsTable tbody");
const searchQuery = document.getElementById("searchQuery");
const searchButton = document.getElementById("searchButton");
const resetButton = document.getElementById("resetButton");
const downloadCsv = document.getElementById("downloadCsv");
const tabs = document.querySelectorAll(".tab-button");
const panels = document.querySelectorAll(".tab-panel");
const ADMIN_PASSWORD = "123";

const STORAGE_KEY = "hotelApplicants";
let applicants = loadApplicants();
let isAuthenticated = false;

function loadApplicants() {
    try {
        const saved = localStorage.getItem(STORAGE_KEY);
        return saved ? JSON.parse(saved) : [];
    } catch (error) {
        console.warn("Failed to load applicants", error);
        return [];
    }
}

function saveApplicants() {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(applicants));
}

function createRandomId() {
    return "APP-" + Math.random().toString(36).substring(2, 10).toUpperCase();
}

function setMessage(element, text, isError = false) {
    element.textContent = text;
    element.style.color = isError ? "#c0392b" : "#2d6a9f";
}

function renderStats() {
    totalApplicants.textContent = applicants.length;
    if (applicants.length === 0) {
        popularPosition.textContent = "N/A";
        avgExperience.textContent = "0";
        return;
    }

    const positionCount = applicants.reduce((acc, item) => {
        acc[item.position] = (acc[item.position] || 0) + 1;
        return acc;
    }, {});

    popularPosition.textContent = Object.entries(positionCount)
        .sort((a, b) => b[1] - a[1])[0][0] || "N/A";

    const avg = applicants.reduce((sum, item) => sum + Number(item.experience), 0) / applicants.length;
    avgExperience.textContent = avg.toFixed(1);
}

function renderTable(records) {
    recordsTableBody.innerHTML = "";
    if (records.length === 0) {
        recordsTableBody.innerHTML = "<tr><td colspan=7 style='text-align:center;color:#667085;'>لا توجد سجلات</td></tr>";
        return;
    }

    records.forEach((record) => {
        const row = document.createElement("tr");
        ["employeeId", "name", "phone", "email", "position", "experience", "notes"].forEach((key) => {
            const cell = document.createElement("td");
            cell.textContent = record[key] || "-";
            row.appendChild(cell);
        });
        recordsTableBody.appendChild(row);
    });
}

function filterRecords(query) {
    const lowerQuery = query.trim().toLowerCase();
    return applicants.filter((item) =>
        [item.employeeId, item.name, item.phone, item.email, item.position, item.experience, item.notes]
            .some((value) => value.toString().toLowerCase().includes(lowerQuery))
    );
}

function downloadCsvFile() {
    if (applicants.length === 0) {
        setMessage(loginMessage, "لا توجد بيانات للتنزيل.", true);
        return;
    }

    const header = ["Employee ID", "Name", "Phone", "Email", "Position", "Experience", "Notes"];
    const rows = applicants.map((item) => [
        item.employeeId,
        item.name,
        item.phone,
        item.email,
        item.position,
        item.experience,
        item.notes,
    ]);

    const csvContent = [header, ...rows]
        .map((row) => row.map((cell) => `"${String(cell).replace(/"/g, '""')}"`).join(","))
        .join("\n");

    const blob = new Blob([csvContent], { type: "text/csv;charset=utf-8;" });
    const url = URL.createObjectURL(blob);
    const anchor = document.createElement("a");
    anchor.href = url;
    anchor.download = "applicants_report.csv";
    anchor.click();
    URL.revokeObjectURL(url);
}

applicationForm.addEventListener("submit", (event) => {
    event.preventDefault();

    const record = {
        employeeId: document.getElementById("employeeId").value.trim() || createRandomId(),
        name: document.getElementById("name").value.trim(),
        phone: document.getElementById("phone").value.trim(),
        email: document.getElementById("email").value.trim(),
        position: document.getElementById("position").value,
        experience: document.getElementById("experience").value.trim() || "0",
        notes: document.getElementById("notes").value.trim(),
    };

    if (!record.name || !record.phone) {
        setMessage(applicationMessage, "يرجى إدخال الاسم ورقم الهاتف.", true);
        return;
    }

    applicants.push(record);
    saveApplicants();
    setMessage(applicationMessage, `تم إرسال الطلب بنجاح! رقم الطلب: ${record.employeeId}`);
    applicationForm.reset();
    renderStats();
});

loginButton.addEventListener("click", () => {
    const passwordInput = document.getElementById("adminPassword").value;
    if (passwordInput === ADMIN_PASSWORD) {
        isAuthenticated = true;
        adminPanel.classList.remove("hidden");
        setMessage(loginMessage, "تم تسجيل الدخول بنجاح.");
        renderStats();
        renderTable(applicants);
    } else {
        setMessage(loginMessage, "كلمة المرور غير صحيحة.", true);
    }
});

logoutButton.addEventListener("click", () => {
    isAuthenticated = false;
    adminPanel.classList.add("hidden");
    document.getElementById("adminPassword").value = "";
    setMessage(loginMessage, "تم تسجيل الخروج.");
});

searchButton.addEventListener("click", () => {
    const results = filterRecords(searchQuery.value);
    renderTable(results);
});

resetButton.addEventListener("click", () => {
    searchQuery.value = "";
    renderTable(applicants);
});

downloadCsv.addEventListener("click", downloadCsvFile);

tabs.forEach((button) => {
    button.addEventListener("click", () => {
        tabs.forEach((other) => other.classList.remove("active"));
        panels.forEach((panel) => panel.classList.remove("active"));
        button.classList.add("active");
        document.getElementById(button.getAttribute("data-target")).classList.add("active");
        setMessage(applicationMessage, "", false);
        setMessage(loginMessage, "", false);
    });
});

renderStats();
renderTable(applicants);
