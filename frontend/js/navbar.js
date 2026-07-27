function renderNavbar() {
    const user = getUserData();
    const currentPath = window.location.pathname;
    let basePath = '';
    if (currentPath.includes('/broker/')) basePath = '../';
    else if (currentPath.includes('/customer/')) basePath = '../';
    else basePath = '';

    let navHTML = `
    <nav class="navbar navbar-expand-lg navbar-dark">
        <div class="container">
            <a class="navbar-brand" href="http://localhost:8080/index.html">
                <i class="bi bi-building"></i>V<span>ivar</span>
            </a>
            <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarNav">
                <span class="navbar-toggler-icon"></span>
            </button>
            <div class="collapse navbar-collapse" id="navbarNav">
                <ul class="navbar-nav ms-auto">`;

    if (!user) {
        navHTML += `
                    <li class="nav-item">
                        <a class="nav-link" href="http://localhost:8080/index.html">Home</a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link" href="http://localhost:8080/customer/browse.html">Browse</a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link" href="http://localhost:8080/login.html">Login</a>
                    </li>
                    <li class="nav-item ms-2">
                        <a class="nav-link btn btn-sm px-3" style="background:var(--accent);border-radius:50px;color:#fff;" href="http://localhost:8080/register.html">Register</a>
                    </li>`;
    } else if (user.role === 'broker') {
        navHTML += `
                    <li class="nav-item">
                        <a class="nav-link" href="http://localhost:8080/broker/dashboard.html">Dashboard</a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link" href="http://localhost:8080/broker/add-property.html">Add Property</a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link" href="http://localhost:8080/broker/my-properties.html">My Properties</a>
                    </li>
                    <li class="nav-item dropdown ms-2">
                        <a class="nav-link dropdown-toggle" href="#" role="button" data-bs-toggle="dropdown" style="background:rgba(255,255,255,0.1);border-radius:50px;padding:6px 16px;">
                            <i class="bi bi-person-circle"></i> ${user.fullName}
                        </a>
                        <ul class="dropdown-menu dropdown-menu-end">
                            <li><a class="dropdown-item" href="#" onclick="logout()"><i class="bi bi-box-arrow-right"></i> Logout</a></li>
                        </ul>
                    </li>`;
    } else {
        navHTML += `
                    <li class="nav-item">
                        <a class="nav-link" href="http://localhost:8080/customer/welcome.html">Home</a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link" href="http://localhost:8080/customer/browse.html">Browse</a>
                    </li>
                    <li class="nav-item dropdown ms-2">
                        <a class="nav-link dropdown-toggle" href="#" role="button" data-bs-toggle="dropdown" style="background:rgba(255,255,255,0.1);border-radius:50px;padding:6px 16px;">
                            <i class="bi bi-person-circle"></i> ${user.fullName}
                        </a>
                        <ul class="dropdown-menu dropdown-menu-end">
                            <li><a class="dropdown-item" href="#" onclick="logout()"><i class="bi bi-box-arrow-right"></i> Logout</a></li>
                        </ul>
                    </li>`;
    }

    navHTML += `
                </ul>
            </div>
        </div>
    </nav>`;

    document.body.insertAdjacentHTML('afterbegin', '<div id="navbar"></div>');
    const navEl = document.getElementById('navbar');
    if (navEl) navEl.innerHTML = navHTML;
}

function renderFooter() {
    const footerHTML = `
    <footer class="footer">
        <div class="container">
            <div class="row">
                <div class="col-md-4 mb-4">
                    <h5><i class="bi bi-building"></i> V<span style="color:var(--accent);">ivar</span></h5>
                    <p class="mt-2">Your trusted real estate platform. Find the best flats, plots, and lands from verified brokers.</p>
                </div>
                <div class="col-md-4 mb-4">
                    <h5>Quick Links</h5>
                    <ul class="list-unstyled mt-2">
                        <li><a href="http://localhost:8080/index.html">Home</a></li>
                        <li><a href="http://localhost:8080/customer/browse.html">Browse Properties</a></li>
                        <li><a href="http://localhost:8080/register.html">Register</a></li>
                    </ul>
                </div>
                <div class="col-md-4 mb-4">
                    <h5>Contact Us</h5>
                    <ul class="list-unstyled mt-2">
                        <li><i class="bi bi-envelope-fill me-2"></i> info@vivar.com</li>
                        <li><i class="bi bi-phone-fill me-2"></i> +91 98765 43210</li>
                        <li><i class="bi bi-geo-alt-fill me-2"></i> Mumbai, India</li>
                    </ul>
                </div>
            </div>
            <hr style="border-color: rgba(255,255,255,0.15);">
            <p class="text-center mb-0" style="color:#78909c;">&copy; 2026 Vivar. All rights reserved.</p>
        </div>
    </footer>`;

    document.body.insertAdjacentHTML('beforeend', footerHTML);
}

document.addEventListener('DOMContentLoaded', function () {
    renderNavbar();
    renderFooter();
});
