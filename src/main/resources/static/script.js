// Common
const apiUrl = "/api";
let token = localStorage.getItem("token");

// ---------------------- Register ----------------------
const registerForm = document.getElementById("registerForm");
if (registerForm) {
    registerForm.addEventListener("submit", async (e) => {
        e.preventDefault();
        const username = document.getElementById("username").value;
        const password = document.getElementById("password").value;

        const res = await fetch(`${apiUrl}/auth/register`, {
            method: "POST",
            headers: {"Content-Type": "application/json"},
            body: JSON.stringify({username, password})
        });

        const data = await res.json();
        if (res.ok) {
            localStorage.setItem("token", data.token);
            window.location.href = "dashboard.html";
        } else {
            alert(data.message || "Registration failed");
        }
    });
}

// ---------------------- Login ----------------------
const loginForm = document.getElementById("loginForm");
if (loginForm) {
    loginForm.addEventListener("submit", async (e) => {
        e.preventDefault();
        const username = document.getElementById("username").value;
        const password = document.getElementById("password").value;

        const res = await fetch(`${apiUrl}/auth/login`, {
            method: "POST",
            headers: {"Content-Type": "application/json"},
            body: JSON.stringify({username, password})
        });

        const data = await res.json();
        if (res.ok) {
            localStorage.setItem("token", data.token);
            window.location.href = "dashboard.html";
        } else {
            alert(data.message || "Login failed");
        }
    });
}

// ---------------------- Dashboard ----------------------
const tradeForm = document.getElementById("tradeForm");
const portfolioTableBody = document.querySelector("#portfolioTable tbody");
const balanceDiv = document.getElementById("balance");
const logoutBtn = document.getElementById("logoutBtn");

async function fetchPortfolio() {
    if (!token) return window.location.href = "login.html";
    const res = await fetch(`${apiUrl}/trades/portfolio`, {
        headers: { Authorization: `Bearer ${token}` }
    });
    const trades = await res.json();
    portfolioTableBody.innerHTML = "";
    let balance = 100000; // default
    trades.forEach(t => {
        const row = `<tr>
            <td>${t.stockSymbol}</td>
            <td>${t.type}</td>
            <td>${t.quantity}</td>
            <td>${t.price}</td>
            <td>${new Date(t.tradeTime).toLocaleString()}</td>
        </tr>`;
        portfolioTableBody.innerHTML += row;

        if (t.type === "BUY") balance -= t.quantity * t.price;
        else balance += t.quantity * t.price;
    });
    balanceDiv.innerText = `Balance: ₹${balance.toFixed(2)}`;
}

if (tradeForm) {
    tradeForm.addEventListener("submit", async (e) => {
        e.preventDefault();
        const stockSymbol = document.getElementById("stockSymbol").value;
        const quantity = document.getElementById("quantity").value;
        const type = document.getElementById("type").value;

        // Fetch real-time stock price
        const priceRes = await fetch(`${apiUrl}/stocks/price/${stockSymbol}`);
        const price = await priceRes.json();

        const res = await fetch(`${apiUrl}/trades/execute`, {
            method: "POST",
            headers: { 
                "Content-Type": "application/json",
                "Authorization": `Bearer ${token}`
            },
            body: JSON.stringify({stockSymbol, quantity, price, type})
        });

        if (res.ok) {
            alert("Trade executed successfully!");
            fetchPortfolio();
        } else {
            const err = await res.json();
            alert(err.message || "Trade failed");
        }
    });
}

if (logoutBtn) {
    logoutBtn.addEventListener("click", () => {
        localStorage.removeItem("token");
        window.location.href = "login.html";
    });
}

// Load portfolio on dashboard
if (portfolioTableBody) fetchPortfolio();
