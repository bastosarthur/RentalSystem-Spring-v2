/**
 * RentalSystem Frontend Controller
 * Connects directly to all 24 REST endpoints across CarController, CustomerController, and RentalController
 * without modifying any Spring Boot backend code.
 */

const state = {
  rentalPlates: [],
  createdFeatures: [],
  overviewFilter: "OPEN",
  rentalSearchMode: "id",
  apiLogs: []
};

// -------------------- Utilities & HTTP Client --------------------

function getBaseUrl() {
  const input = document.getElementById("base-url-input");
  const val = (input && input.value.trim()) || "http://localhost:8080";
  return val.replace(/\/+$/, "");
}

function formatCurrency(value) {
  if (value === null || value === undefined || isNaN(Number(value))) return "—";
  return Number(value).toLocaleString("en-US", {
    style: "currency",
    currency: "USD"
  });
}

function formatErrorData(data) {
  if (data === null || data === undefined) return "Unknown error";
  if (typeof data === "string") return data;
  if (typeof data === "object") {
    return data.message || data.error || JSON.stringify(data);
  }
  return String(data);
}

function escapeHtml(str) {
  if (str === null || str === undefined) return "";
  return String(str)
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;");
}

function showToast(title, message, type = "info") {
  const container = document.getElementById("toast-container");
  const toast = document.createElement("div");
  toast.className = `toast ${type}`;
  toast.innerHTML = `
    <div class="toast-title">
      <span>${escapeHtml(title)}</span>
    </div>
    <div class="toast-msg">${escapeHtml(message)}</div>
  `;
  container.appendChild(toast);
  setTimeout(() => {
    toast.style.opacity = "0";
    toast.style.transition = "opacity 0.25s ease";
    setTimeout(() => toast.remove(), 260);
  }, 4800);
}

function addApiLog(method, url, requestBody, status, responseData, ok) {
  const timestamp = new Date().toLocaleTimeString();
  state.apiLogs.unshift({ timestamp, method, url, requestBody, status, responseData, ok });
  if (state.apiLogs.length > 30) state.apiLogs.pop();

  const summary = document.getElementById("last-call-summary");
  summary.textContent = `[${timestamp}] ${method} ${url} -> HTTP ${status}`;

  const dot = document.getElementById("server-dot");
  const statusText = document.getElementById("server-status-text");
  if (status > 0) {
    dot.className = "dot online";
    statusText.textContent = "Connected to Backend";
  } else {
    dot.className = "dot error";
    statusText.textContent = "Backend Unreachable";
  }

  renderApiLogs();
}

function renderApiLogs() {
  const list = document.getElementById("api-log-list");
  if (state.apiLogs.length === 0) {
    list.innerHTML = `<div class="empty-cell">Every REST call made by the dashboard will appear here.</div>`;
    return;
  }

  list.innerHTML = state.apiLogs
    .map((entry) => {
      const respStr =
        typeof entry.responseData === "object"
          ? JSON.stringify(entry.responseData)
          : String(entry.responseData ?? "");
      const reqStr = entry.requestBody ? ` | Payload: ${JSON.stringify(entry.requestBody)}` : "";
      return `
        <div class="log-entry">
          <div class="log-entry-top">
            <span><strong>${escapeHtml(entry.method)}</strong> ${escapeHtml(entry.url)}${escapeHtml(reqStr)}</span>
            <span class="${entry.ok ? "log-ok" : "log-err"}">HTTP ${entry.status} · ${entry.timestamp}</span>
          </div>
          <div class="log-detail">Response: ${escapeHtml(respStr)}</div>
        </div>
      `;
    })
    .join("");
}

/**
 * Unified API request helper.
 * Uses XMLHttpRequest when sending a JSON body on GET requests (such as /rentals/search/cpf)
 * because browser fetch() forbids bodies on GET requests, whereas Spring MVC @GetMapping + @RequestBody expects one.
 */
function apiRequest(method, path, body = undefined) {
  const url = `${getBaseUrl()}${path}`;

  if (method.toUpperCase() === "GET" && body !== undefined) {
    return new Promise((resolve) => {
      const xhr = new XMLHttpRequest();
      xhr.open("GET", url, true);
      xhr.setRequestHeader("Content-Type", "application/json");
      xhr.setRequestHeader("Accept", "application/json, text/plain, */*");

      xhr.onreadystatechange = function () {
        if (xhr.readyState !== 4) return;
        const status = xhr.status;
        const ok = status >= 200 && status < 300;
        let parsed = xhr.responseText;
        try {
          parsed = JSON.parse(xhr.responseText);
        } catch (_) {}

        addApiLog("GET", path, body, status, parsed, ok);
        resolve({ ok, status, data: parsed });
      };

      xhr.onerror = function () {
        const msg = "Network error: Could not connect to Spring Boot server on " + getBaseUrl();
        addApiLog("GET", path, body, 0, msg, false);
        resolve({ ok: false, status: 0, data: msg });
      };

      xhr.send(JSON.stringify(body));
    });
  }

  const options = {
    method: method.toUpperCase(),
    headers: {
      "Accept": "application/json, text/plain, */*"
    }
  };

  if (body !== undefined) {
    options.headers["Content-Type"] = "application/json";
    options.body = JSON.stringify(body);
  }

  return fetch(url, options)
    .then(async (res) => {
      const text = await res.text();
      let parsed = text;
      try {
        parsed = JSON.parse(text);
      } catch (_) {}

      addApiLog(options.method, path, body, res.status, parsed, res.ok);
      return { ok: res.ok, status: res.status, data: parsed };
    })
    .catch((err) => {
      const msg = `Network error: ${err.message}. Make sure RentalApplication is running on ${getBaseUrl()}.`;
      addApiLog(options.method, path, body, 0, msg, false);
      return { ok: false, status: 0, data: msg };
    });
}

// -------------------- Navigation & UI Scaffolding --------------------

const VIEW_META = {
  overview: {
    title: "Dashboard Overview",
    subtitle: "Real-time rental operations, fleet status, and KPI summary"
  },
  rentals: {
    title: "Rentals Management",
    subtitle: "Create rentals, complete/cancel contracts, adjust return dates, and search across 7 criteria"
  },
  cars: {
    title: "Fleet & Vehicle Features",
    subtitle: "Register vehicles, manage car features, and inspect fleet availability"
  },
  customers: {
    title: "Customers Directory",
    subtitle: "Register new customers, lookup profiles by CPF, and update contact records"
  },
  reports: {
    title: "Analytics & Reports",
    subtitle: "Global rental KPIs and per-customer spending & duration analytics"
  }
};

function switchView(viewName) {
  document.querySelectorAll(".nav-item").forEach((btn) => {
    btn.classList.toggle("active", btn.dataset.view === viewName);
  });
  document.querySelectorAll(".view-section").forEach((sec) => {
    sec.classList.toggle("active", sec.id === `view-${viewName}`);
  });
  if (VIEW_META[viewName]) {
    document.getElementById("page-title").textContent = VIEW_META[viewName].title;
    document.getElementById("page-subtitle").textContent = VIEW_META[viewName].subtitle;
  }
}

// -------------------- Rendering Helpers --------------------

function statusBadgeHtml(status) {
  const s = (status || "").toUpperCase();
  const cls =
    s === "ACTIVE"
      ? "badge-active"
      : s === "RESERVED"
      ? "badge-reserved"
      : s === "COMPLETED"
      ? "badge-completed"
      : "badge-canceled";
  return `<span class="badge ${cls}">${escapeHtml(s)}</span>`;
}

function renderCarTagsHtml(carList) {
  if (!Array.isArray(carList) || carList.length === 0) return "—";
  return `<div class="car-tag-list">${carList
    .map(
      (c) =>
        `<span class="car-mini-tag" title="${escapeHtml(c.brand)} ${escapeHtml(c.model)} (${formatCurrency(
          c.dailyRate
        )}/day)">${escapeHtml(c.plate)} · ${escapeHtml(c.model)}</span>`
    )
    .join("")}</div>`;
}

function renderRentalRows(rentals, tbodyId, includeActions = true) {
  const tbody = document.getElementById(tbodyId);
  if (!Array.isArray(rentals) || rentals.length === 0) {
    tbody.innerHTML = `<tr><td colspan="${includeActions ? 9 : 7}" class="empty-cell">No rentals matched your query.</td></tr>`;
    return;
  }

  tbody.innerHTML = rentals
    .map((r) => {
      const status = (r.status || "").toUpperCase();
      const canAct = status === "ACTIVE" || status === "RESERVED";
      const actionsHtml = includeActions
        ? `<td>
            <div class="btn-group">
              ${
                status === "ACTIVE"
                  ? `<button class="btn btn-xs btn-success" onclick="quickCompleteRental(${r.rentalId})">Complete</button>`
                  : ""
              }
              ${
                canAct
                  ? `<button class="btn btn-xs btn-secondary" onclick="prefillReturnDateUpdate(${r.rentalId}, '${escapeHtml(
                      r.returnDate
                    )}')">Edit Date</button>
                     <button class="btn btn-xs btn-danger" onclick="quickCancelRental(${r.rentalId})">Cancel</button>`
                  : `<span class="small-muted">Closed</span>`
              }
            </div>
          </td>`
        : "";

      if (!includeActions) {
        return `
          <tr>
            <td class="mono">#${r.rentalId}</td>
            <td>${statusBadgeHtml(r.status)}</td>
            <td class="mono">${escapeHtml(r.initialDate)}</td>
            <td class="mono">${escapeHtml(r.returnDate)}</td>
            <td>${r.totalDays}d</td>
            <td><strong>${formatCurrency(r.totalPrice)}</strong></td>
            <td>${renderCarTagsHtml(r.carList)}</td>
          </tr>
        `;
      }

      return `
        <tr>
          <td class="mono">#${r.rentalId}</td>
          <td class="mono">${escapeHtml(r.customerCpf)}</td>
          <td>${statusBadgeHtml(r.status)}</td>
          <td class="mono">${escapeHtml(r.initialDate)}</td>
          <td class="mono">${escapeHtml(r.returnDate)}</td>
          <td>${r.totalDays}d</td>
          <td><strong>${formatCurrency(r.totalPrice)}</strong></td>
          <td>${renderCarTagsHtml(r.carList)}</td>
          ${actionsHtml}
        </tr>
      `;
    })
    .join("");
}

// -------------------- Overview & Global KPIs --------------------

async function loadOverviewData() {
  const [countRes, avgPriceRes, avgDaysRes, activeRes, reservedRes] = await Promise.all([
    apiRequest("GET", "/rentals/reports/rentalscount"),
    apiRequest("GET", "/rentals/reports/avgrentalprice"),
    apiRequest("GET", "/rentals/reports/avgrentaldays"),
    apiRequest("GET", "/rentals/search/status?status=ACTIVE"),
    apiRequest("GET", "/rentals/search/status?status=RESERVED")
  ]);

  const totalCount = countRes.ok ? countRes.data : "—";
  const avgPrice = avgPriceRes.ok ? formatCurrency(avgPriceRes.data) : "—";
  const avgDays =
    avgDaysRes.ok && avgDaysRes.data !== null && !isNaN(Number(avgDaysRes.data))
      ? `${Number(avgDaysRes.data).toFixed(1)} days`
      : "—";

  const activeList = activeRes.ok && Array.isArray(activeRes.data) ? activeRes.data : [];
  const reservedList = reservedRes.ok && Array.isArray(reservedRes.data) ? reservedRes.data : [];

  document.getElementById("kpi-total-rentals").textContent = totalCount;
  document.getElementById("kpi-avg-price").textContent = avgPrice;
  document.getElementById("kpi-avg-days").textContent = avgDays;
  document.getElementById("kpi-active-reserved").textContent =
    activeRes.ok || reservedRes.ok ? activeList.length + reservedList.length : "—";
  document.getElementById("kpi-status-breakdown").textContent = `Active: ${activeList.length} · Reserved: ${reservedList.length}`;

  // Also sync Analytics tab KPIs
  document.getElementById("rep-total-count").textContent = totalCount;
  document.getElementById("rep-avg-price").textContent = avgPrice;
  document.getElementById("rep-avg-days").textContent = avgDays;

  await filterOverviewTable(state.overviewFilter, activeList, reservedList);
}

async function filterOverviewTable(filter, cachedActive = null, cachedReserved = null) {
  state.overviewFilter = filter;
  document.querySelectorAll("[data-overview-filter]").forEach((btn) => {
    btn.classList.toggle("active", btn.dataset.overviewFilter === filter);
  });

  if (filter === "OPEN") {
    const active =
      cachedActive || (await apiRequest("GET", "/rentals/search/status?status=ACTIVE")).data || [];
    const reserved =
      cachedReserved || (await apiRequest("GET", "/rentals/search/status?status=RESERVED")).data || [];
    const combined = [...(Array.isArray(active) ? active : []), ...(Array.isArray(reserved) ? reserved : [])];
    renderRentalRows(combined, "overview-rentals-tbody", true);
    return;
  }

  const res = await apiRequest("GET", `/rentals/search/status?status=${encodeURIComponent(filter)}`);
  renderRentalRows(res.ok ? res.data : [], "overview-rentals-tbody", true);
}

// -------------------- Rentals Actions --------------------

function renderPlateChips() {
  const container = document.getElementById("rental-plates-chips");
  if (state.rentalPlates.length === 0) {
    container.innerHTML = `<span class="chip-placeholder">No plates added yet (add 1 or more plates)</span>`;
    return;
  }
  container.innerHTML = state.rentalPlates
    .map(
      (plate) => `
      <span class="chip">
        ${escapeHtml(plate)}
        <button type="button" onclick="removeRentalPlate('${escapeHtml(plate)}')" title="Remove">&times;</button>
      </span>
    `
    )
    .join("");
}

window.removeRentalPlate = function (plate) {
  state.rentalPlates = state.rentalPlates.filter((p) => p !== plate);
  renderPlateChips();
};

function updateRentalDaysPreview() {
  const initVal = document.getElementById("rental-initial-date").value;
  const retVal = document.getElementById("rental-return-date").value;
  const banner = document.getElementById("rental-days-preview");

  if (!initVal || !retVal) {
    banner.innerHTML =
      "Select initial and return dates to preview billable days (<code>ACTIVE</code> if starting today, <code>RESERVED</code> if future).";
    return;
  }

  const d1 = new Date(initVal + "T00:00:00");
  const d2 = new Date(retVal + "T00:00:00");
  const diffDays = Math.round((d2 - d1) / (1000 * 60 * 60 * 24));
  const billable = diffDays + 1;

  if (billable <= 0) {
    banner.innerHTML = `<strong>Warning:</strong> Return date must be on or after initial date.`;
    return;
  }

  const todayStr = new Date().toISOString().split("T")[0];
  const expectedStatus = initVal === todayStr ? "ACTIVE" : initVal > todayStr ? "RESERVED" : "INVALID (Past Date)";
  banner.innerHTML = `Billable Days: <strong>${billable} day(s)</strong> (inclusive) · Initial Status: <code>${expectedStatus}</code>`;
}

window.quickCompleteRental = async function (rentalId) {
  const res = await apiRequest("PUT", `/rentals/complete/${rentalId}`);
  if (res.ok) {
    showToast("Rental Completed", formatErrorData(res.data), "success");
    loadOverviewData();
  } else {
    showToast(`Cannot Complete Rental #${rentalId} (${res.status})`, formatErrorData(res.data), "error");
  }
};

window.quickCancelRental = async function (rentalId) {
  const res = await apiRequest("PUT", `/rentals/cancel/${rentalId}`);
  if (res.ok) {
    showToast("Rental Canceled", formatErrorData(res.data), "success");
    loadOverviewData();
  } else {
    showToast(`Cannot Cancel Rental #${rentalId} (${res.status})`, formatErrorData(res.data), "error");
  }
};

window.prefillReturnDateUpdate = function (rentalId, currentReturnDate) {
  switchView("rentals");
  document.getElementById("update-date-rental-id").value = rentalId;
  if (currentReturnDate) {
    document.getElementById("update-new-return-date").value = currentReturnDate;
  }
  document.getElementById("update-new-return-date").focus();
  showToast("Ready to Update Date", `Loaded Rental #${rentalId} into the Update Return Date form.`, "info");
};

function configureRentalSearchInput(mode) {
  state.rentalSearchMode = mode;
  document.querySelectorAll("#rental-search-tabs .tab-btn").forEach((btn) => {
    btn.classList.toggle("active", btn.dataset.searchMode === mode);
  });

  const container = document.getElementById("rental-search-input-container");
  const configs = {
    id: {
      label: `Rental ID (<code>GET /rentals/search/{rentalId}</code>)`,
      html: `<input type="number" id="rental-search-val" min="1" placeholder="Enter Rental ID..." required />`
    },
    status: {
      label: `Rental Status (<code>GET /rentals/search/status?status=...</code>)`,
      html: `<select id="rental-search-val">
              <option value="ACTIVE">ACTIVE</option>
              <option value="RESERVED">RESERVED</option>
              <option value="COMPLETED">COMPLETED</option>
              <option value="CANCELED">CANCELED</option>
            </select>`
    },
    activeDate: {
      label: `Active on Date (<code>GET /rentals/search/date?date=YYYY-MM-DD</code>)`,
      html: `<input type="date" id="rental-search-val" required />`
    },
    initialDate: {
      label: `Initial Start Date (<code>GET /rentals/search/initialdate/date?date=YYYY-MM-DD</code>)`,
      html: `<input type="date" id="rental-search-val" required />`
    },
    returnDate: {
      label: `Scheduled Return Date (<code>GET /rentals/search/returndate/date?date=YYYY-MM-DD</code>)`,
      html: `<input type="date" id="rental-search-val" required />`
    },
    cpf: {
      label: `Customer CPF (<code>POST /rentals/search/cpf</code>)`,
      html: `<input type="text" id="rental-search-val" maxlength="11" placeholder="12345678901" required />`
    },
    name: {
      label: `Customer Name (<code>POST /rentals/search/name</code>)`,
      html: `<input type="text" id="rental-search-val" placeholder="e.g. Arthur" required />`
    }
  };

  const cfg = configs[mode];
  container.innerHTML = `<label for="rental-search-val">${cfg.label}</label>${cfg.html}`;
}

// -------------------- Cars & Features --------------------

function renderCarRows(cars) {
  const tbody = document.getElementById("cars-search-tbody");
  if (!Array.isArray(cars) || cars.length === 0) {
    tbody.innerHTML = `<tr><td colspan="7" class="empty-cell">No vehicles found.</td></tr>`;
    return;
  }

  tbody.innerHTML = cars
    .map((c) => {
      const isRented = c.activeRental !== null && c.activeRental !== undefined;
      return `
        <tr>
          <td class="mono"><strong>${escapeHtml(c.plate)}</strong></td>
          <td>${escapeHtml(c.brand)}</td>
          <td>${escapeHtml(c.model)}</td>
          <td><strong>${formatCurrency(c.dailyRate)}</strong> / day</td>
          <td>${
            isRented
              ? `<span class="badge badge-reserved">RENTED</span>`
              : `<span class="badge badge-active">AVAILABLE</span>`
          }</td>
          <td class="mono">${isRented ? `#${c.activeRental}` : "—"}</td>
          <td>
            ${
              !isRented
                ? `<button class="btn btn-xs btn-primary" onclick="useCarInRental('${escapeHtml(
                    c.plate
                  )}')">Rent Car</button>`
                : `<button class="btn btn-xs btn-secondary" onclick="inspectRentalById(${c.activeRental})">View Rental</button>`
            }
          </td>
        </tr>
      `;
    })
    .join("");
}

window.useCarInRental = function (plate) {
  const clean = plate.toUpperCase();
  if (!state.rentalPlates.includes(clean)) {
    state.rentalPlates.push(clean);
    renderPlateChips();
  }
  switchView("rentals");
  showToast("Vehicle Added", `Added plate ${clean} to the New Rental form.`, "info");
};

window.inspectRentalById = async function (rentalId) {
  switchView("rentals");
  configureRentalSearchInput("id");
  document.getElementById("rental-search-val").value = rentalId;
  const res = await apiRequest("GET", `/rentals/search/${rentalId}`);
  if (res.ok && res.data) {
    renderRentalRows([res.data], "rentals-search-tbody", true);
  }
};

function renderCreatedFeatures() {
  const container = document.getElementById("created-features-list");
  if (state.createdFeatures.length === 0) {
    container.innerHTML = `<span class="chip-placeholder">Newly registered features will appear here with their returned IDs.</span>`;
    return;
  }
  container.innerHTML = state.createdFeatures
    .map(
      (f) => `
      <span class="chip clickable" onclick="appendFeatureIdToCar(${f.id})" title="Click to add ID ${f.id} to Car form">
        #${f.id} · ${escapeHtml(f.name)}
      </span>
    `
    )
    .join("");
}

window.appendFeatureIdToCar = function (id) {
  const input = document.getElementById("car-features-ids");
  const existing = input.value
    .split(",")
    .map((s) => s.trim())
    .filter(Boolean);
  if (!existing.includes(String(id))) {
    existing.push(String(id));
    input.value = existing.join(", ");
  }
};

// -------------------- Event Listeners --------------------

document.addEventListener("DOMContentLoaded", () => {
  // Set today's date as default on date inputs where convenient
  const today = new Date().toISOString().split("T")[0];
  document.getElementById("rental-initial-date").value = today;
  document.getElementById("search-car-date").value = today;

  // Sidebar navigation
  document.querySelectorAll(".nav-item").forEach((btn) => {
    btn.addEventListener("click", () => switchView(btn.dataset.view));
  });

  // Quick action buttons
  document.querySelectorAll("[data-goto]").forEach((btn) => {
    btn.addEventListener("click", () => switchView(btn.dataset.goto));
  });

  // Refresh all
  document.getElementById("btn-refresh-all").addEventListener("click", () => {
    loadOverviewData();
    showToast("Refreshing", "Fetching latest KPIs and rental statuses from backend...", "info");
  });

  // API Drawer toggle
  const drawer = document.getElementById("api-drawer");
  document.getElementById("btn-toggle-inspector").addEventListener("click", () => {
    drawer.classList.toggle("collapsed");
  });
  document.getElementById("btn-expand-drawer").addEventListener("click", (e) => {
    e.stopPropagation();
    drawer.classList.toggle("collapsed");
  });
  document.getElementById("api-drawer-bar").addEventListener("click", () => {
    drawer.classList.toggle("collapsed");
  });
  document.getElementById("btn-clear-logs").addEventListener("click", (e) => {
    e.stopPropagation();
    state.apiLogs = [];
    renderApiLogs();
  });

  // Overview table filters
  document.querySelectorAll("[data-overview-filter]").forEach((btn) => {
    btn.addEventListener("click", () => filterOverviewTable(btn.dataset.overviewFilter));
  });

  // Rental plate chips
  document.getElementById("btn-add-plate").addEventListener("click", () => {
    const input = document.getElementById("rental-plate-input");
    const plate = input.value.trim().toUpperCase();
    if (!plate) return;
    if (plate.length !== 6) {
      showToast("Invalid Plate", "Car plates must be 6 characters (e.g. ABC123).", "error");
      return;
    }
    if (!state.rentalPlates.includes(plate)) {
      state.rentalPlates.push(plate);
      renderPlateChips();
    }
    input.value = "";
    input.focus();
  });

  document.getElementById("rental-plate-input").addEventListener("keydown", (e) => {
    if (e.key === "Enter") {
      e.preventDefault();
      document.getElementById("btn-add-plate").click();
    }
  });

  document.getElementById("rental-initial-date").addEventListener("change", updateRentalDaysPreview);
  document.getElementById("rental-return-date").addEventListener("change", updateRentalDaysPreview);

  // POST /rentals/register
  document.getElementById("form-register-rental").addEventListener("submit", async (e) => {
    e.preventDefault();
    const pendingPlate = document.getElementById("rental-plate-input").value.trim().toUpperCase();
    if (pendingPlate && pendingPlate.length === 6 && !state.rentalPlates.includes(pendingPlate)) {
      state.rentalPlates.push(pendingPlate);
      document.getElementById("rental-plate-input").value = "";
      renderPlateChips();
    }

    if (state.rentalPlates.length === 0) {
      showToast("Missing Vehicle", "Please add at least one car plate to the rental.", "error");
      return;
    }

    const payload = {
      cpf: document.getElementById("rental-cpf").value.trim(),
      carPlateList: state.rentalPlates,
      initialDate: document.getElementById("rental-initial-date").value,
      returnDate: document.getElementById("rental-return-date").value
    };

    const res = await apiRequest("POST", "/rentals/register", payload);
    if (res.ok) {
      showToast("Rental Registered", `Created Rental ID #${res.data}`, "success");
      state.rentalPlates = [];
      renderPlateChips();
      loadOverviewData();
    } else {
      showToast(`Rental Failed (${res.status})`, formatErrorData(res.data), "error");
    }
  });

  // PUT /rentals/complete/{rentalId}
  document.getElementById("btn-complete-rental").addEventListener("click", async () => {
    const id = document.getElementById("action-rental-id").value;
    if (!id) {
      showToast("Missing ID", "Enter a Rental ID to complete.", "error");
      return;
    }
    await quickCompleteRental(id);
  });

  // PUT /rentals/cancel/{rentalId}
  document.getElementById("btn-cancel-rental").addEventListener("click", async () => {
    const id = document.getElementById("action-rental-id").value;
    if (!id) {
      showToast("Missing ID", "Enter a Rental ID to cancel.", "error");
      return;
    }
    await quickCancelRental(id);
  });

  // PUT /rentals/update/returndate
  document.getElementById("form-update-return-date").addEventListener("submit", async (e) => {
    e.preventDefault();
    const payload = {
      rentalId: Number(document.getElementById("update-date-rental-id").value),
      date: document.getElementById("update-new-return-date").value
    };
    const res = await apiRequest("PUT", "/rentals/update/returndate", payload);
    if (res.ok) {
      showToast("Return Date Updated", formatErrorData(res.data), "success");
      loadOverviewData();
    } else {
      showToast(`Update Failed (${res.status})`, formatErrorData(res.data), "error");
    }
  });

  // Rental search tabs
  document.querySelectorAll("#rental-search-tabs .tab-btn").forEach((btn) => {
    btn.addEventListener("click", () => configureRentalSearchInput(btn.dataset.searchMode));
  });

  // Execute Rental Search (7 endpoints)
  document.getElementById("form-search-rentals").addEventListener("submit", async (e) => {
    e.preventDefault();
    const val = document.getElementById("rental-search-val").value.trim();
    if (!val) return;

    let res;
    switch (state.rentalSearchMode) {
      case "id":
        res = await apiRequest("GET", `/rentals/search/${encodeURIComponent(val)}`);
        if (res.ok && res.data) {
          renderRentalRows([res.data], "rentals-search-tbody", true);
        } else {
          renderRentalRows([], "rentals-search-tbody", true);
          showToast(`Search Error (${res.status})`, formatErrorData(res.data), "error");
        }
        return;

      case "status":
        res = await apiRequest("GET", `/rentals/search/status?status=${encodeURIComponent(val)}`);
        break;

      case "activeDate":
        res = await apiRequest("GET", `/rentals/search/date?date=${encodeURIComponent(val)}`);
        break;

      case "initialDate":
        res = await apiRequest("GET", `/rentals/search/initialdate/date?date=${encodeURIComponent(val)}`);
        break;

      case "returnDate":
        res = await apiRequest("GET", `/rentals/search/returndate/date?date=${encodeURIComponent(val)}`);
        break;

      case "cpf":
        res = await apiRequest("POST", "/rentals/search/cpf", { cpf: val });
        break;

      case "name":
        res = await apiRequest("POST", "/rentals/search/name", { name: val });
        break;
    }

    if (res && res.ok) {
      renderRentalRows(Array.isArray(res.data) ? res.data : [], "rentals-search-tbody", true);
    } else if (res) {
      renderRentalRows([], "rentals-search-tbody", true);
      showToast(`Search Error (${res.status})`, formatErrorData(res.data), "error");
    }
  });

  // POST /cars/registercar
  document.getElementById("form-register-car").addEventListener("submit", async (e) => {
    e.preventDefault();
    const rawFeatures = document.getElementById("car-features-ids").value.trim();
    const featuresId = rawFeatures
      ? rawFeatures
          .split(",")
          .map((s) => Number(s.trim()))
          .filter((n) => !isNaN(n) && n > 0)
      : [];

    const payload = {
      car: {
        plate: document.getElementById("car-plate").value.trim().toUpperCase(),
        brand: document.getElementById("car-brand").value.trim(),
        model: document.getElementById("car-model").value.trim(),
        dailyRate: Number(document.getElementById("car-daily-rate").value)
      },
      featuresId
    };

    const res = await apiRequest("POST", "/cars/registercar", payload);
    if (res.ok) {
      showToast("Vehicle Registered", formatErrorData(res.data), "success");
      e.target.reset();
    } else {
      showToast(`Car Registration Failed (${res.status})`, formatErrorData(res.data), "error");
    }
  });

  // POST /cars/features
  document.getElementById("form-register-feature").addEventListener("submit", async (e) => {
    e.preventDefault();
    const featureName = document.getElementById("feature-name").value.trim();
    if (!featureName) return;

    const res = await apiRequest("POST", "/cars/features", { feature: featureName });
    if (res.ok) {
      const id = res.data;
      state.createdFeatures.push({ id, name: featureName });
      renderCreatedFeatures();
      showToast("Feature Created", `Feature "${featureName}" saved with ID #${id}.`, "success");
      e.target.reset();
    } else {
      showToast(`Feature Error (${res.status})`, formatErrorData(res.data), "error");
    }
  });

  // GET /cars/searchplate/{plate}?plate={plate}
  document.getElementById("form-search-car-plate").addEventListener("submit", async (e) => {
    e.preventDefault();
    const plate = document.getElementById("search-car-plate").value.trim().toUpperCase();
    const res = await apiRequest(
      "GET",
      `/cars/searchplate/${encodeURIComponent(plate)}?plate=${encodeURIComponent(plate)}`
    );
    if (res.ok && res.data) {
      renderCarRows([res.data]);
    } else {
      renderCarRows([]);
      showToast(`Car Lookup (${res.status})`, formatErrorData(res.data), "error");
    }
  });

  // GET /cars/search/{registdate}?registdate={registdate}
  document.getElementById("form-search-car-date").addEventListener("submit", async (e) => {
    e.preventDefault();
    const date = document.getElementById("search-car-date").value;
    const res = await apiRequest(
      "GET",
      `/cars/search/${encodeURIComponent(date)}?registdate=${encodeURIComponent(date)}`
    );
    if (res.ok) {
      renderCarRows(Array.isArray(res.data) ? res.data : []);
    } else {
      renderCarRows([]);
      showToast(`Car Search (${res.status})`, formatErrorData(res.data), "error");
    }
  });

  // POST /customers/register
  document.getElementById("form-register-customer").addEventListener("submit", async (e) => {
    e.preventDefault();
    const payload = {
      cpf: document.getElementById("cust-cpf").value.trim(),
      name: document.getElementById("cust-name").value.trim(),
      email: document.getElementById("cust-email").value.trim(),
      phone: document.getElementById("cust-phone").value.trim()
    };
    const res = await apiRequest("POST", "/customers/register", payload);
    if (res.ok) {
      showToast("Customer Registered", formatErrorData(res.data), "success");
      e.target.reset();
    } else {
      showToast(`Registration Failed (${res.status})`, formatErrorData(res.data), "error");
    }
  });

  // POST /customers/search/cpf
  document.getElementById("form-search-customer").addEventListener("submit", async (e) => {
    e.preventDefault();
    const cpf = document.getElementById("search-cust-cpf").value.trim();
    const res = await apiRequest("POST", "/customers/search/cpf", { cpf });
    const box = document.getElementById("customer-profile-box");

    if (res.ok && res.data) {
      const c = res.data;
      // Prefill update forms for convenience
      document.getElementById("upd-email-cpf").value = c.cpf;
      document.getElementById("upd-phone-cpf").value = c.cpf;

      box.innerHTML = `
        <div class="profile-grid">
          <div class="profile-field">
            <span>Full Name</span>
            <strong>${escapeHtml(c.name)}</strong>
          </div>
          <div class="profile-field">
            <span>CPF</span>
            <strong class="mono">${escapeHtml(c.cpf)}</strong>
          </div>
          <div class="profile-field">
            <span>Email</span>
            <strong>${escapeHtml(c.email)}</strong>
          </div>
          <div class="profile-field">
            <span>Phone</span>
            <strong class="mono">${escapeHtml(c.phone)}</strong>
          </div>
          <div class="profile-field">
            <span>Active Rental</span>
            <strong>${
              c.rentalId
                ? `<span class="badge badge-active">Rental #${c.rentalId}</span>`
                : `<span class="small-muted">None</span>`
            }</strong>
          </div>
          <div class="profile-field" style="display:flex;align-items:flex-end;">
            ${
              c.rentalId
                ? `<button type="button" class="btn btn-xs btn-primary" onclick="inspectRentalById(${c.rentalId})">Inspect Rental #${c.rentalId}</button>`
                : ""
            }
          </div>
        </div>
      `;
    } else {
      box.innerHTML = `<p class="empty-cell">${escapeHtml(formatErrorData(res.data))}</p>`;
      showToast(`Customer Lookup (${res.status})`, formatErrorData(res.data), "error");
    }
  });

  // PUT /customers/update/email
  document.getElementById("form-update-cust-email").addEventListener("submit", async (e) => {
    e.preventDefault();
    const payload = {
      cpf: document.getElementById("upd-email-cpf").value.trim(),
      email: document.getElementById("upd-new-email").value.trim()
    };
    const res = await apiRequest("PUT", "/customers/update/email", payload);
    if (res.ok) {
      showToast("Email Updated", formatErrorData(res.data), "success");
      e.target.reset();
    } else {
      showToast(`Email Update Failed (${res.status})`, formatErrorData(res.data), "error");
    }
  });

  // PUT /customers/update/phone/
  document.getElementById("form-update-cust-phone").addEventListener("submit", async (e) => {
    e.preventDefault();
    const payload = {
      cpf: document.getElementById("upd-phone-cpf").value.trim(),
      phone: document.getElementById("upd-new-phone").value.trim()
    };
    const res = await apiRequest("PUT", "/customers/update/phone/", payload);
    if (res.ok) {
      showToast("Phone Updated", formatErrorData(res.data), "success");
      e.target.reset();
    } else {
      showToast(`Phone Update Failed (${res.status})`, formatErrorData(res.data), "error");
    }
  });

  // Global Reports Refresh
  document.getElementById("btn-refresh-global-reports").addEventListener("click", loadOverviewData);

  // Customer Analytics (3 endpoints)
  document.getElementById("form-customer-analytics").addEventListener("submit", async (e) => {
    e.preventDefault();
    const cpf = document.getElementById("analytics-cust-cpf").value.trim();
    if (!cpf) return;

    const [priceRes, daysRes, historyRes] = await Promise.all([
      apiRequest("POST", "/rentals/reports/customeravgrentalprice", { cpf }),
      apiRequest("POST", "/rentals/reports/customeravgrentaldays", { cpf }),
      apiRequest("POST", "/rentals/search/cpf", { cpf })
    ]);

    if (!priceRes.ok && priceRes.status === 404) {
      showToast("Customer Not Found", formatErrorData(priceRes.data), "error");
      document.getElementById("cust-rep-avg-price").textContent = "—";
      document.getElementById("cust-rep-avg-days").textContent = "—";
      renderRentalRows([], "cust-analytics-history-tbody", false);
      return;
    }

    document.getElementById("cust-rep-avg-price").textContent = priceRes.ok
      ? formatCurrency(priceRes.data)
      : "—";
    document.getElementById("cust-rep-avg-days").textContent =
      daysRes.ok && daysRes.data !== null && !isNaN(Number(daysRes.data))
        ? `${Number(daysRes.data).toFixed(1)} days`
        : "—";

    renderRentalRows(
      historyRes.ok && Array.isArray(historyRes.data) ? historyRes.data : [],
      "cust-analytics-history-tbody",
      false
    );
  });

  // Initial load on startup
  loadOverviewData();
});
