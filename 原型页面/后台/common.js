function loadPage(page) {
    window.location.href = page;
}

function logout() {
    if (confirm('确定要退出登录吗？')) {
        sessionStorage.removeItem('isAdminLoggedIn');
        sessionStorage.removeItem('adminName');
        window.location.href = '登录.html';
    }
}

// 检查登录状态
window.addEventListener('DOMContentLoaded', function() {
    const isLoggedIn = sessionStorage.getItem('isAdminLoggedIn');
    if (isLoggedIn !== 'true') {
        window.location.href = '登录.html';
    }
});

// 菜单项点击效果
document.querySelectorAll('.menu-item').forEach(item => {
    item.addEventListener('click', function() {
        document.querySelectorAll('.menu-item').forEach(i => i.classList.remove('active'));
        this.classList.add('active');
    });
});


