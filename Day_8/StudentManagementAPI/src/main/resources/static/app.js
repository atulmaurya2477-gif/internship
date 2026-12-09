const pageSize = 10;
let studentPage = 0;
let teacherPage = 0;
let toastTimer;
let studentSearchTimer;

const byId = (id) => document.getElementById(id);
const studentForm = byId("student-form");
const teacherForm = byId("teacher-form");

async function request(url, options = {}) {
    const response = await fetch(url, {
        ...options,
        headers: {
            ...(options.body ? { "Content-Type": "application/json" } : {}),
            ...options.headers
        }
    });
    if (!response.ok) {
        let detail = `Request failed (${response.status})`;
        try {
            const body = await response.json();
            detail = body.detail || body.message || body.error || detail;
        } catch {
            const text = await response.text();
            if (text) detail = text;
        }
        throw new Error(detail);
    }
    if (response.status === 204) return null;
    return response.json();
}

function showToast(message, isError = false) {
    const toast = byId("toast");
    toast.textContent = message;
    toast.classList.toggle("error", isError);
    toast.classList.add("visible");
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => toast.classList.remove("visible"), 3500);
}

function updateLastUpdated() {
    byId("last-updated").textContent = new Intl.DateTimeFormat(undefined, {
        hour: "numeric",
        minute: "2-digit"
    }).format(new Date());
}

function makeCell(value, className) {
    const cell = document.createElement("td");
    cell.textContent = value ?? "";
    if (className) cell.className = className;
    return cell;
}

function makeAction(label, action, isDelete = false) {
    const button = document.createElement("button");
    button.type = "button";
    button.textContent = label;
    button.className = `action-button${isDelete ? " delete" : ""}`;
    button.addEventListener("click", action);
    return button;
}

function appendActionCell(row, actions) {
    const cell = document.createElement("td");
    const group = document.createElement("div");
    group.className = "actions";
    actions.forEach((action) => group.append(action));
    cell.append(group);
    row.append(cell);
}

async function loadDepartments() {
    const departments = await request("/departments");
    byId("stat-departments").textContent = departments.length;
    const selectIds = ["student-department", "department-filter"];
    for (const selectId of selectIds) {
        const select = byId(selectId);
        const firstOption = select.options[0];
        select.replaceChildren(firstOption);
        for (const department of departments) {
            const option = document.createElement("option");
            option.value = department.id;
            option.textContent = department.name;
            select.append(option);
        }
    }
}

async function loadStats() {
    try {
        const [students, teachers] = await Promise.all([
            request("/students?page=0&size=1"),
            request("/teachers?page=0&size=1")
        ]);
        byId("stat-students").textContent = students.totalElements;
        byId("stat-teachers").textContent = teachers.totalElements;
        byId("nav-student-count").textContent = students.totalElements;
        byId("nav-teacher-count").textContent = teachers.totalElements;
    } catch (error) {
        showToast(`Could not load overview: ${error.message}`, true);
    }
}

async function loadStudents() {
    const params = new URLSearchParams({ page: studentPage, size: pageSize });
    const search = byId("student-search").value.trim();
    if (search) params.set("search", search);
    const department = byId("department-filter").value;
    if (department) {
        const selected = byId("department-filter").selectedOptions[0];
        params.set("dept", selected.textContent);
    }
    try {
        const result = await request(`/students?${params}`);
        const body = byId("students-body");
        body.replaceChildren();
        for (const student of result.content) {
            const row = document.createElement("tr");
            row.append(makeCell(student.name));
            row.append(makeCell(student.email));
            const departmentCell = document.createElement("td");
            const chip = document.createElement("span");
            chip.className = "dept-chip";
            chip.textContent = student.department?.name || "Unassigned";
            departmentCell.append(chip);
            row.append(departmentCell);
            row.append(makeCell(Number(student.cgpa).toFixed(2)));
            appendActionCell(row, [
                makeAction("Edit", () => editStudent(student)),
                makeAction("Delete", () => deleteStudent(student), true)
            ]);
            body.append(row);
        }
        byId("students-empty").hidden = result.content.length > 0;
        byId("student-count").textContent =
            `${result.totalElements} ${result.totalElements === 1 ? "student" : "students"}`;
        byId("student-page-label").textContent =
            `Page ${result.totalPages === 0 ? 0 : result.number + 1} of ${result.totalPages}`;
        byId("student-previous").disabled = result.first;
        byId("student-next").disabled = result.last || result.totalPages === 0;
        updateLastUpdated();
    } catch (error) {
        showToast(error.message, true);
    }
}

async function loadTeachers() {
    const params = new URLSearchParams({
        page: teacherPage,
        size: pageSize,
        name: byId("teacher-search").value.trim()
    });
    try {
        const result = await request(`/teachers?${params}`);
        const body = byId("teachers-body");
        body.replaceChildren();
        for (const teacher of result.content) {
            const row = document.createElement("tr");
            row.append(makeCell(teacher.name));
            row.append(makeCell(teacher.email));
            row.append(makeCell(teacher.specialization || "—"));
            appendActionCell(row, [
                makeAction("Edit", () => editTeacher(teacher)),
                makeAction("Delete", () => deleteTeacher(teacher), true)
            ]);
            body.append(row);
        }
        byId("teachers-empty").hidden = result.content.length > 0;
        byId("teacher-count").textContent =
            `${result.totalElements} ${result.totalElements === 1 ? "teacher" : "teachers"}`;
        byId("teacher-page-label").textContent =
            `Page ${result.totalPages === 0 ? 0 : result.number + 1} of ${result.totalPages}`;
        byId("teacher-previous").disabled = result.first;
        byId("teacher-next").disabled = result.last || result.totalPages === 0;
        updateLastUpdated();
    } catch (error) {
        showToast(error.message, true);
    }
}

function openStudentForm(student) {
    studentForm.reset();
    byId("student-id").value = student?.id || "";
    byId("student-form-title").textContent = student ? "Edit student" : "Add student";
    if (student) {
        byId("student-name").value = student.name;
        byId("student-email").value = student.email;
        byId("student-cgpa").value = student.cgpa;
        byId("student-department").value = student.department?.id || "";
    }
    studentForm.hidden = false;
    studentForm.scrollIntoView({ behavior: "smooth", block: "nearest" });
}

function editStudent(student) {
    openStudentForm(student);
}

async function saveStudent(event) {
    event.preventDefault();
    const id = byId("student-id").value;
    const payload = {
        name: byId("student-name").value.trim(),
        email: byId("student-email").value.trim(),
        cgpa: Number(byId("student-cgpa").value),
        department: { id: Number(byId("student-department").value) }
    };
    try {
        await request(id ? `/students/${id}` : "/students", {
            method: id ? "PUT" : "POST",
            body: JSON.stringify(payload)
        });
        studentForm.hidden = true;
        studentPage = 0;
        await Promise.all([loadStudents(), loadStats()]);
        showToast(id ? "Student updated." : "Student added.");
    } catch (error) {
        showToast(error.message, true);
    }
}

async function deleteStudent(student) {
    if (!confirm(`Delete ${student.name}?`)) return;
    try {
        await request(`/students/${student.id}`, { method: "DELETE" });
        await Promise.all([loadStudents(), loadStats()]);
        showToast("Student deleted.");
    } catch (error) {
        showToast(error.message, true);
    }
}

function openTeacherForm(teacher) {
    teacherForm.reset();
    byId("teacher-id").value = teacher?.id || "";
    byId("teacher-form-title").textContent = teacher ? "Edit teacher" : "Add teacher";
    if (teacher) {
        byId("teacher-name").value = teacher.name;
        byId("teacher-email").value = teacher.email;
        byId("teacher-specialization").value = teacher.specialization || "";
    }
    teacherForm.hidden = false;
    teacherForm.scrollIntoView({ behavior: "smooth", block: "nearest" });
}

function editTeacher(teacher) {
    openTeacherForm(teacher);
}

async function saveTeacher(event) {
    event.preventDefault();
    const id = byId("teacher-id").value;
    const payload = {
        name: byId("teacher-name").value.trim(),
        email: byId("teacher-email").value.trim(),
        specialization: byId("teacher-specialization").value.trim()
    };
    try {
        await request(id ? `/teachers/${id}` : "/teachers", {
            method: id ? "PUT" : "POST",
            body: JSON.stringify(payload)
        });
        teacherForm.hidden = true;
        teacherPage = 0;
        await Promise.all([loadTeachers(), loadStats()]);
        showToast(id ? "Teacher updated." : "Teacher added.");
    } catch (error) {
        showToast(error.message, true);
    }
}

async function deleteTeacher(teacher) {
    if (!confirm(`Delete ${teacher.name}?`)) return;
    try {
        await request(`/teachers/${teacher.id}`, { method: "DELETE" });
        await Promise.all([loadTeachers(), loadStats()]);
        showToast("Teacher deleted.");
    } catch (error) {
        showToast(error.message, true);
    }
}

function showPanel(panel) {
    const showStudents = panel === "students";
    byId("students-panel").hidden = !showStudents;
    byId("teachers-panel").hidden = showStudents;
    byId("students-tab").classList.toggle("active", showStudents);
    byId("students-tab").setAttribute("aria-selected", String(showStudents));
    byId("teachers-tab").classList.toggle("active", !showStudents);
    byId("teachers-tab").setAttribute("aria-selected", String(!showStudents));
    byId("page-title").textContent = showStudents ? "Student records" : "Teacher records";
    byId("page-description").textContent = showStudents
        ? "Search, organize, and manage student information."
        : "Search, organize, and manage faculty information.";
    byId("breadcrumb-current").textContent = showStudents ? "Students" : "Teachers";
}

async function fetchAllPages(endpoint, filters) {
    const records = [];
    let page = 0;
    let totalPages = 1;
    while (page < totalPages) {
        const params = new URLSearchParams(filters);
        params.set("page", page);
        params.set("size", 100);
        const result = await request(`${endpoint}?${params}`);
        records.push(...result.content);
        totalPages = result.totalPages;
        page += 1;
    }
    return records;
}

function csvValue(value) {
    return `"${String(value ?? "").replaceAll('"', '""')}"`;
}

function downloadCsv(filename, columns, rows) {
    const content = [columns, ...rows]
        .map((row) => row.map(csvValue).join(","))
        .join("\r\n");
    const blob = new Blob(["\uFEFF", content], { type: "text/csv;charset=utf-8" });
    const url = URL.createObjectURL(blob);
    const link = document.createElement("a");
    link.href = url;
    link.download = filename;
    document.body.append(link);
    link.click();
    link.remove();
    URL.revokeObjectURL(url);
}

async function exportStudents() {
    try {
        const filters = new URLSearchParams();
        const department = byId("department-filter").value;
        const search = byId("student-search").value.trim();
        if (department) filters.set("dept", byId("department-filter").selectedOptions[0].textContent);
        if (search) filters.set("search", search);
        const students = await fetchAllPages("/students", filters);
        downloadCsv("students.csv",
            ["Name", "Email", "Department", "CGPA"],
            students.map((student) => [
                student.name,
                student.email,
                student.department?.name || "",
                student.cgpa
            ]));
        showToast(`Exported ${students.length} student records.`);
    } catch (error) {
        showToast(`Could not export students: ${error.message}`, true);
    }
}

async function exportTeachers() {
    try {
        const filters = new URLSearchParams();
        const search = byId("teacher-search").value.trim();
        if (search) filters.set("name", search);
        const teachers = await fetchAllPages("/teachers", filters);
        downloadCsv("teachers.csv",
            ["Name", "Email", "Specialization"],
            teachers.map((teacher) => [teacher.name, teacher.email, teacher.specialization]));
        showToast(`Exported ${teachers.length} teacher records.`);
    } catch (error) {
        showToast(`Could not export teachers: ${error.message}`, true);
    }
}

async function refreshRecords() {
    try {
        await Promise.all([loadDepartments(), loadStats(), loadStudents(), loadTeachers()]);
        showToast("Campus records refreshed.");
    } catch (error) {
        showToast(`Could not refresh records: ${error.message}`, true);
    }
}

byId("students-tab").addEventListener("click", () => showPanel("students"));
byId("teachers-tab").addEventListener("click", () => showPanel("teachers"));
byId("add-student-button").addEventListener("click", () => openStudentForm());
byId("add-teacher-button").addEventListener("click", () => openTeacherForm());
studentForm.addEventListener("submit", saveStudent);
teacherForm.addEventListener("submit", saveTeacher);
document.querySelectorAll("[data-close]").forEach((button) => {
    button.addEventListener("click", () => { byId(button.dataset.close).hidden = true; });
});
byId("department-filter").addEventListener("change", () => {
    studentPage = 0;
    loadStudents();
});
byId("student-previous").addEventListener("click", () => {
    if (studentPage > 0) studentPage -= 1;
    loadStudents();
});
byId("student-next").addEventListener("click", () => {
    studentPage += 1;
    loadStudents();
});
byId("teacher-previous").addEventListener("click", () => {
    if (teacherPage > 0) teacherPage -= 1;
    loadTeachers();
});
byId("teacher-next").addEventListener("click", () => {
    teacherPage += 1;
    loadTeachers();
});
byId("student-search").addEventListener("input", () => {
    clearTimeout(studentSearchTimer);
    studentSearchTimer = setTimeout(() => {
        studentPage = 0;
        loadStudents();
    }, 250);
});
let teacherSearchTimer;
byId("teacher-search").addEventListener("input", () => {
    clearTimeout(teacherSearchTimer);
    teacherSearchTimer = setTimeout(() => {
        teacherPage = 0;
        loadTeachers();
    }, 250);
});
byId("export-students").addEventListener("click", exportStudents);
byId("export-teachers").addEventListener("click", exportTeachers);
byId("refresh-button").addEventListener("click", refreshRecords);

async function initialize() {
    try {
        await Promise.all([loadDepartments(), loadStudents(), loadTeachers(), loadStats()]);
    } catch (error) {
        showToast(`Could not load portal data: ${error.message}`, true);
    }
}

initialize();
