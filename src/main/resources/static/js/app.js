const pages = ["login-page", "history-page", "admin-page", "members-page", "trainers-page", "plans-page", "memberships-page", "register-page", "home-page", "payment-page", "receipt-page"];
const state = { username: "", memberId: null, selectedPlan: null, selectedDates: null, editingMemberId: null };

function showPage(pageId) {
    pages.forEach((id) => document.getElementById(id).classList.toggle("hidden", id !== pageId));
}

async function request(url, options = {}) {
    const response = await fetch(url, {
        headers: { "Content-Type": "application/json", ...(options.headers || {}) },
        ...options
    });
    const data = await response.json().catch(() => ({}));
    if (!response.ok) throw new Error(data.message || "The request could not be completed.");
    return data;
}

function showMessage(id, message, success = false) {
    const element = document.getElementById(id);
    element.textContent = message;
    element.style.color = success ? "#009d96" : "#b43737";
}

function openTrainersManagement() {
    showPage("trainers-page");
    loadTrainerIds();
}

function openPlansManagement() {
    showPage("plans-page");
    loadManagementPlanIds();
}

function openMembershipsManagement() {
    showPage("memberships-page");
    loadMembershipIds();
    loadMembershipTrainers();
}

async function login(event) {
    event.preventDefault();
    try {
        const result = await request("/api/login", {
            method: "POST",
            body: JSON.stringify({
                username: document.getElementById("login-username").value,
                password: document.getElementById("login-password").value
            })
        });
        state.username = result.username;
        if (result.role === "admin") {
            document.getElementById("admin-welcome").textContent = `Welcome, ${state.username}. Select an area to manage.`;
            showPage("admin-page");
        } else {
            state.memberId = result.memberId;
            document.getElementById("member-welcome").textContent = `Welcome, ${state.username}. Select your plan and preferred dates.`;
            await loadPlans();
            showPage("home-page");
        }
    } catch (error) {
        showMessage("login-message", error.message);
    }
}

async function loadMemberIds() {
    const select = document.getElementById("member-id");
    select.innerHTML = '<option value="">Select member ID</option>';
    try {
        const ids = await request("/api/members/ids");
        ids.forEach((id) => select.add(new Option(id, id)));
    } catch (error) {
        showMessage("member-message", `Could not load member IDs: ${error.message}`);
    }
}

async function loadMember() {
    const id = document.getElementById("member-id").value;
    if (!id) return;
    try {
        const member = await request(`/api/members/${id}`);
        state.editingMemberId = member.memberId;
        document.getElementById("member-name").value = member.name;
        document.getElementById("member-gender").value = member.gender;
        document.getElementById("member-dob").value = member.dob;
        document.getElementById("member-phone").value = member.phone;
        document.getElementById("member-email").value = member.email;
        document.getElementById("member-password").value = member.password;
        document.getElementById("member-status").value = member.status;
        document.getElementById("member-username").value = member.username;
    } catch (error) {
        showMessage("member-message", error.message);
    }
}

function memberData() {
    return {
        memberId: Number(document.getElementById("member-id").value),
        name: document.getElementById("member-name").value,
        gender: document.getElementById("member-gender").value,
        dob: document.getElementById("member-dob").value,
        phone: document.getElementById("member-phone").value,
        email: document.getElementById("member-email").value,
        password: document.getElementById("member-password").value,
        status: document.getElementById("member-status").value,
        username: document.getElementById("member-username").value
    };
}

function validateMemberData(data) {
    if (!Number.isInteger(data.memberId) || data.memberId <= 0) {
        return "Member ID must be a positive whole number.";
    }
    if (!data.name.trim() || !data.gender || !data.dob || !data.phone.trim()
        || !data.email.trim() || !data.password || !data.status || !data.username.trim()) {
        return "Please complete every member detail.";
    }
    if (!/^[0-9]{10}$/.test(data.phone.trim())) {
        return "Phone number must contain exactly 10 digits.";
    }
    if (!/^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$/.test(data.email.trim())) {
        return "Please enter a valid email address.";
    }
    if (data.password.length < 5) {
        return "Password must contain at least 5 characters.";
    }
    const date = new Date(`${data.dob}T00:00:00`);
    if (Number.isNaN(date.getTime()) || date > new Date()) {
        return "Date of birth must be a valid date that is not in the future.";
    }
    return null;
}

async function updateMember() {
    const data = memberData();
    const validationError = validateMemberData(data);
    if (validationError) return showMessage("member-message", validationError);
    try {
        const result = await request(`/api/members/${data.memberId}`, { method: "PUT", body: JSON.stringify(data) });
        showMessage("member-message", result.message, true);
    } catch (error) {
        showMessage("member-message", error.message);
    }
}

async function deleteMember() {
    const id = document.getElementById("member-id").value;
    if (!id) return showMessage("member-message", "Please enter or select a Member ID.");
    if (!window.confirm(`Are you sure you want to delete member ${id}?`)) return;
    try {
        const result = await request(`/api/members/${id}`, { method: "DELETE" });
        showMessage("member-message", result.message, true);
        resetMember();
    } catch (error) {
        showMessage("member-message", error.message);
    }
}

function resetMember() {
    document.getElementById("member-form").reset();
    state.editingMemberId = null;
    document.getElementById("member-id").value = "";
    loadMemberIds();
    showMessage("member-message", "");
}

async function loadTrainerIds() {
    const select = document.getElementById("trainer-id");
    select.innerHTML = '<option value="">Select trainer ID</option>';
    try {
        const ids = await request("/api/trainers/ids");
        ids.forEach((id) => select.add(new Option(id, id)));
    } catch (error) {
        showMessage("trainer-message", `Could not load trainer IDs: ${error.message}`);
    }
}

async function loadTrainer() {
    const id = document.getElementById("trainer-id").value;
    if (!id) return;
    try {
        const trainer = await request(`/api/trainers/${id}`);
        document.getElementById("trainer-name").value = trainer.name;
        document.getElementById("trainer-gender").value = trainer.gender;
        document.getElementById("trainer-phone").value = trainer.phone;
        document.getElementById("trainer-email").value = trainer.email;
        document.getElementById("trainer-specialization").value = trainer.specialization;
        document.getElementById("trainer-salary").value = trainer.salary;
        document.getElementById("trainer-password").value = trainer.password;
        document.getElementById("trainer-status").value = trainer.status;
    } catch (error) {
        showMessage("trainer-message", error.message);
    }
}

function trainerData() {
    const id = document.getElementById("trainer-id").value;
    return {
        trainerId: id ? Number(id) : null,
        name: document.getElementById("trainer-name").value,
        gender: document.getElementById("trainer-gender").value,
        phone: document.getElementById("trainer-phone").value,
        email: document.getElementById("trainer-email").value,
        specialization: document.getElementById("trainer-specialization").value,
        salary: document.getElementById("trainer-salary").value,
        password: document.getElementById("trainer-password").value,
        status: document.getElementById("trainer-status").value
    };
}

function validateTrainerData(data, requireId) {
    if (requireId && (!Number.isInteger(data.trainerId) || data.trainerId <= 0)) {
        return "Please select an existing Trainer ID.";
    }
    if (!data.name.trim() || !data.gender || !data.phone.trim() || !data.email.trim()
        || !data.specialization.trim() || !data.salary || !data.password || !data.status) {
        return "Please complete every trainer detail.";
    }
    if (!/^[0-9]{10}$/.test(data.phone.trim())) {
        return "Phone number must contain exactly 10 digits.";
    }
    if (!/^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$/.test(data.email.trim())) {
        return "Please enter a valid email address.";
    }
    if (data.password.length < 5) {
        return "Password must contain at least 5 characters.";
    }
    if (!Number.isFinite(Number(data.salary)) || Number(data.salary) <= 0) {
        return "Salary must be a positive number.";
    }
    return null;
}

async function addTrainer() {
    const data = trainerData();
    const validationError = validateTrainerData(data, false);
    if (validationError) return showMessage("trainer-message", validationError);
    try {
        const result = await request("/api/trainers", { method: "POST", body: JSON.stringify(data) });
        showMessage("trainer-message", result.message, true);
        document.getElementById("trainer-form").reset();
        await loadTrainerIds();
    } catch (error) {
        showMessage("trainer-message", error.message);
    }
}

async function updateTrainer() {
    const data = trainerData();
    const validationError = validateTrainerData(data, true);
    if (validationError) return showMessage("trainer-message", validationError);
    try {
        const result = await request(`/api/trainers/${data.trainerId}`, { method: "PUT", body: JSON.stringify(data) });
        showMessage("trainer-message", result.message, true);
    } catch (error) {
        showMessage("trainer-message", error.message);
    }
}

async function deleteTrainer() {
    const id = document.getElementById("trainer-id").value;
    if (!id) return showMessage("trainer-message", "Please select a Trainer ID.");
    if (!window.confirm(`Are you sure you want to delete trainer ${id}?`)) return;
    try {
        const result = await request(`/api/trainers/${id}`, { method: "DELETE" });
        showMessage("trainer-message", result.message, true);
        resetTrainer();
    } catch (error) {
        showMessage("trainer-message", error.message);
    }
}

function resetTrainer() {
    document.getElementById("trainer-form").reset();
    loadTrainerIds();
    showMessage("trainer-message", "");
}

async function loadManagementPlanIds() {
    const select = document.getElementById("management-plan-id");
    select.innerHTML = '<option value="">Select plan ID</option>';
    try {
        const plans = await request("/api/management/plans");
        plans.forEach((plan) => select.add(new Option(plan.planId, plan.planId)));
    } catch (error) {
        showMessage("plan-management-message", `Could not load plan IDs: ${error.message}`);
    }
}

async function loadManagementPlan() {
    const id = document.getElementById("management-plan-id").value;
    if (!id) return;
    try {
        const plan = await request(`/api/management/plans/${id}`);
        document.getElementById("management-plan-name").value = plan.planName;
        document.getElementById("management-plan-duration").value = plan.durationMonths;
        document.getElementById("management-plan-price").value = plan.price;
        document.getElementById("management-plan-description").value = plan.description;
    } catch (error) {
        showMessage("plan-management-message", error.message);
    }
}

function managementPlanData() {
    const id = document.getElementById("management-plan-id").value;
    return {
        planId: id ? Number(id) : null,
        planName: document.getElementById("management-plan-name").value,
        durationMonths: document.getElementById("management-plan-duration").value,
        price: document.getElementById("management-plan-price").value,
        description: document.getElementById("management-plan-description").value
    };
}

function validateManagementPlan(data, requireId) {
    if (requireId && (!Number.isInteger(data.planId) || data.planId <= 0)) {
        return "Please select an existing Plan ID.";
    }
    if (!data.planName.trim() || !data.durationMonths || !data.price || !data.description.trim()) {
        return "Please complete every membership plan detail.";
    }
    if (!Number.isInteger(Number(data.durationMonths)) || Number(data.durationMonths) <= 0) {
        return "Duration must be a positive whole number of months.";
    }
    if (!Number.isFinite(Number(data.price)) || Number(data.price) <= 0) {
        return "Price must be a positive number.";
    }
    return null;
}

async function addPlan() {
    const data = managementPlanData();
    const validationError = validateManagementPlan(data, false);
    if (validationError) return showMessage("plan-management-message", validationError);
    try {
        const result = await request("/api/management/plans", { method: "POST", body: JSON.stringify(data) });
        showMessage("plan-management-message", result.message, true);
        resetManagementPlan(false);
    } catch (error) {
        showMessage("plan-management-message", error.message);
    }
}

async function updatePlanManagement() {
    const data = managementPlanData();
    const validationError = validateManagementPlan(data, true);
    if (validationError) return showMessage("plan-management-message", validationError);
    try {
        const result = await request(`/api/management/plans/${data.planId}`, { method: "PUT", body: JSON.stringify(data) });
        showMessage("plan-management-message", result.message, true);
    } catch (error) {
        showMessage("plan-management-message", error.message);
    }
}

async function deletePlan() {
    const id = document.getElementById("management-plan-id").value;
    if (!id) return showMessage("plan-management-message", "Please select a Plan ID.");
    if (!window.confirm(`Are you sure you want to delete plan ${id}?`)) return;
    try {
        const result = await request(`/api/management/plans/${id}`, { method: "DELETE" });
        showMessage("plan-management-message", result.message, true);
        resetManagementPlan(false);
    } catch (error) {
        showMessage("plan-management-message", error.message);
    }
}

function resetManagementPlan(showMessageText = true) {
    document.getElementById("plan-management-form").reset();
    loadManagementPlanIds();
    if (showMessageText) showMessage("plan-management-message", "");
}

async function loadMembershipIds() {
    const select = document.getElementById("management-membership-id");
    select.innerHTML = '<option value="">Select membership ID</option>';
    try {
        const memberships = await request("/api/management/memberships");
        memberships.forEach((membership) => select.add(new Option(membership.membershipId, membership.membershipId)));
    } catch (error) {
        showMessage("membership-management-message", `Could not load membership IDs: ${error.message}`);
    }
}

async function loadMembershipTrainers() {
    const select = document.getElementById("management-membership-trainer-id");
    select.innerHTML = '<option value="">No trainer assigned</option>';
    try {
        const ids = await request("/api/trainers/ids");
        ids.forEach((id) => select.add(new Option(id, id)));
    } catch (error) {
        showMessage("membership-management-message", `Could not load trainers: ${error.message}`);
    }
}

async function loadMembershipDetails() {
    const id = document.getElementById("management-membership-id").value;
    if (!id) return;
    try {
        const membership = await request(`/api/management/memberships/${id}`);
        document.getElementById("management-membership-member-id").value = membership.memberId;
        document.getElementById("management-membership-member-name").value = membership.memberName;
        document.getElementById("management-membership-plan-name").value = membership.planName;
        document.getElementById("management-membership-start-date").value = membership.startDate;
        document.getElementById("management-membership-end-date").value = membership.endDate;
        document.getElementById("management-membership-status").value = membership.status;
        document.getElementById("management-membership-trainer-id").value = membership.trainerId || "";
    } catch (error) {
        showMessage("membership-management-message", error.message);
    }
}

async function assignMembershipTrainer() {
    const membershipId = document.getElementById("management-membership-id").value;
    const trainerId = document.getElementById("management-membership-trainer-id").value;
    if (!membershipId) return showMessage("membership-management-message", "Please select a Membership ID.");
    if (!trainerId) return showMessage("membership-management-message", "Please select a Trainer ID.");
    try {
        const result = await request(`/api/management/memberships/${membershipId}/trainer`, {
            method: "PUT", body: JSON.stringify({ trainerId: Number(trainerId) })
        });
        showMessage("membership-management-message", result.message, true);
        await loadMembershipDetails();
    } catch (error) {
        showMessage("membership-management-message", error.message);
    }
}

async function deleteMembership() {
    const membershipId = document.getElementById("management-membership-id").value;
    if (!membershipId) return showMessage("membership-management-message", "Please select a Membership ID.");
    if (!window.confirm(`Are you sure you want to delete membership ${membershipId}?`)) return;
    try {
        const result = await request(`/api/management/memberships/${membershipId}`, { method: "DELETE" });
        showMessage("membership-management-message", result.message, true);
        resetMembershipManagement(false);
    } catch (error) {
        showMessage("membership-management-message", error.message);
    }
}

function resetMembershipManagement(showMessageText = true) {
    document.getElementById("membership-management-form").reset();
    loadMembershipIds();
    loadMembershipTrainers();
    if (showMessageText) showMessage("membership-management-message", "");
}

async function register(event) {
    event.preventDefault();
    const data = {
        name: document.getElementById("register-name").value,
        gender: document.getElementById("register-gender").value,
        dob: document.getElementById("register-dob").value,
        phone: document.getElementById("register-phone").value,
        email: document.getElementById("register-email").value,
        password: document.getElementById("register-password").value,
        username: document.getElementById("register-username").value
    };
    try {
        const result = await request("/api/register", { method: "POST", body: JSON.stringify(data) });
        showMessage("register-message", result.message, true);
        document.getElementById("register-form").reset();
    } catch (error) {
        showMessage("register-message", error.message);
    }
}

async function loadPlans() {
    const select = document.getElementById("plan-name");
    select.innerHTML = '<option>Select a plan</option>';
    try {
        const plans = await request("/api/management/plans");
        plans.forEach((plan) => {
            const planId = plan.planId ?? plan.PlanID;
            const planName = plan.planName ?? plan.PlanName;
            const price = plan.price ?? plan.Price;
            const durationMonths = plan.durationMonths ?? plan.DurationMonths;
            const description = plan.description ?? plan.Description ?? "";
            const option = new Option(planName, planName);
            option.dataset.planId = planId;
            option.dataset.price = price;
            option.dataset.durationMonths = durationMonths;
            option.dataset.description = description;
            select.add(option);
        });
    } catch (error) {
        window.alert("Could not load membership plans from the database.");
    }
}

function updatePlanDetails() {
    const option = document.getElementById("plan-name").selectedOptions[0];
    document.getElementById("plan-price").value = option?.dataset.price || "";
    document.getElementById("plan-description").value = option?.dataset.description || "";
}

function resetPlan() {
    document.getElementById("plan-form").reset();
    updatePlanDetails();
    showMessage("plan-message", "");
}

async function openMembershipHistory() {
    showPage("history-page");
    const list = document.getElementById("history-list");
    list.innerHTML = "";
    showMessage("history-message", "");
    if (!state.memberId && state.username) {
        try {
            const member = await request(`/api/members/by-username/${encodeURIComponent(state.username)}`);
            state.memberId = member.memberId;
        } catch (error) {
            return showMessage("history-message", error.message);
        }
    }
    if (!state.memberId) return showMessage("history-message", "Your member account could not be identified.");
    try {
        const memberships = await request(`/api/members/${state.memberId}/memberships`);
        if (memberships.length === 0) {
            return showMessage("history-message", "No membership history found.", true);
        }
        memberships.forEach((membership) => {
            const item = document.createElement("article");
            item.className = "history-item";
            item.innerHTML = `<p><strong>Membership ID:</strong> ${membership.membershipId}</p>
                <p><strong>Plan name:</strong> ${membership.planName}</p>
                <p><strong>Start date:</strong> ${membership.startDate}</p>
                <p><strong>End date:</strong> ${membership.endDate}</p>
                <p><strong>Status:</strong> ${membership.status}</p>
                <p><strong>Trainer ID:</strong> ${membership.trainerId ?? "Not assigned"}</p>`;
            list.appendChild(item);
        });
    } catch (error) {
        showMessage("history-message", error.message);
    }
}

function proceedToPayment() {
    const option = document.getElementById("plan-name").selectedOptions[0];
    const startValue = document.getElementById("plan-start").value;
    const endValue = document.getElementById("plan-end").value;
    if (!option || !option.value || !startValue || !endValue) {
        return showMessage("plan-message", "Please select a plan and enter both dates.");
    }
    const durationMonths = Number(option.dataset.durationMonths);
    const startDate = startValue.split("T")[0];
    const endDate = endValue.split("T")[0];
    const start = parseCalendarDate(startDate);
    const end = parseCalendarDate(endDate);
    if (!Number.isInteger(durationMonths) || durationMonths <= 0 || !start || !end) {
        return showMessage("plan-message", "Please enter valid membership dates.");
    }
    if (end.getTime() <= start.getTime()) {
        return showMessage("plan-message", "End date must be after the start date.");
    }
    const expectedEnd = new Date(start);
    expectedEnd.setMonth(expectedEnd.getMonth() + durationMonths);
    if (expectedEnd.getTime() !== end.getTime()) {
        return showMessage("plan-message", `The selected dates must cover exactly ${durationMonths} month(s).`);
    }
    state.selectedPlan = {
        planId: Number(option.dataset.planId),
        planName: option.value,
        durationMonths,
        price: option.dataset.price
    };
    state.selectedDates = { start: startValue, end: endValue };
    document.getElementById("payment-plan-name").value = state.selectedPlan.planName;
    document.getElementById("payment-amount").value = state.selectedPlan.price;
    document.getElementById("payment-duration").value = `${durationMonths} month(s)`;
    document.getElementById("payment-start").value = startValue;
    document.getElementById("payment-end").value = endValue;
    showPage("payment-page");
}

function parseCalendarDate(value) {
    const parts = value.split("-").map(Number);
    if (parts.length !== 3 || parts.some((part) => !Number.isInteger(part))) return null;
    const date = new Date(Date.UTC(parts[0], parts[1] - 1, parts[2]));
    return date.getUTCFullYear() === parts[0] && date.getUTCMonth() === parts[1] - 1
        && date.getUTCDate() === parts[2] ? date : null;
}

async function payMembership() {
    if (!state.memberId && state.username) {
        try {
            const member = await request(`/api/members/by-username/${encodeURIComponent(state.username)}`);
            state.memberId = member.memberId;
        } catch (error) {
            return showMessage("payment-message", error.message);
        }
    }
    if (!state.memberId || !state.selectedPlan || !state.selectedDates) {
        return showMessage("payment-message", "Your payment details are incomplete. Please return Home and select the plan and dates again.");
    }
    if (!window.confirm("Are you sure you want to make this payment?")) return;
    try {
        const result = await request("/api/memberships", {
            method: "POST",
            body: JSON.stringify({ memberId: state.memberId, planId: state.selectedPlan.planId,
                startDate: state.selectedDates.start.slice(0, 10), endDate: state.selectedDates.end.slice(0, 10) })
        });
        document.getElementById("receipt-details").innerHTML = `
            <p><strong>Receipt ID:</strong> ${result.membershipId}</p>
            <p><strong>Member:</strong> ${state.username}</p>
            <p><strong>Plan:</strong> ${result.planName}</p>
            <p><strong>Amount paid:</strong> ${result.amount}</p>
            <p><strong>Start date:</strong> ${result.startDate}</p>
            <p><strong>End date:</strong> ${result.endDate}</p>
            <p><strong>Status:</strong> ${result.status}</p>`;
        showPage("receipt-page");
        window.setTimeout(() => showPage("home-page"), 10000);
    } catch (error) {
        showMessage("payment-message", error.message);
    }
}

document.getElementById("login-form").addEventListener("submit", login);
document.getElementById("register-form").addEventListener("submit", register);
document.getElementById("member-id").addEventListener("change", loadMember);
document.getElementById("trainer-id").addEventListener("change", loadTrainer);
document.getElementById("management-plan-id").addEventListener("change", loadManagementPlan);
document.getElementById("management-membership-id").addEventListener("change", loadMembershipDetails);
document.getElementById("plan-name").addEventListener("change", updatePlanDetails);
document.querySelector('[data-action="proceed-payment"]').addEventListener("click", proceedToPayment);
document.querySelector('[data-action="membership-history"]').addEventListener("click", openMembershipHistory);
document.querySelector('[data-action="members-management"]').addEventListener("click", () => {
    showPage("members-page");
    loadMemberIds();
});
document.querySelector('[data-action="trainers-management"]').addEventListener("click", () => {
    openTrainersManagement();
});
document.addEventListener("click", (event) => {
    const actionTarget = event.target.closest("[data-action]");
    if (!actionTarget) return;
    const action = actionTarget.dataset.action;
    if (action === "register") showPage("register-page");
    if (action === "back-login" || action === "logout") showPage("login-page");
    if (action === "admin-home") showPage("admin-page");
    if (action === "update-member") updateMember();
    if (action === "delete-member") deleteMember();
    if (action === "reset-member") resetMember();
    if (action === "add-trainer") addTrainer();
    if (action === "update-trainer") updateTrainer();
    if (action === "delete-trainer") deleteTrainer();
    if (action === "reset-trainer") resetTrainer();
    if (action === "add-plan") addPlan();
    if (action === "update-plan") updatePlanManagement();
    if (action === "delete-plan") deletePlan();
    if (action === "reset-plan-management") resetManagementPlan();
    if (action === "assign-membership-trainer") assignMembershipTrainer();
    if (action === "delete-membership") deleteMembership();
    if (action === "reset-membership-management") resetMembershipManagement();
    if (action === "reset-plan") resetPlan();
    if (action === "pay-membership") payMembership();
    if (action === "back-home") { showPage("home-page"); }
});
