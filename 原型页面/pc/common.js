// 公共JavaScript函数

// 检查登录状态
function checkLoginStatus() {
    const isLoggedIn = localStorage.getItem('isLoggedIn') === 'true';
    const userName = localStorage.getItem('userName');
    
    if (isLoggedIn && userName) {
        const userMenu = document.querySelector('.user-menu');
        if (userMenu) {
            const menuHTML = `
                <div class="user-avatar">${userName.charAt(0)}</div>
                <span>${userName}</span>
            `;
            userMenu.innerHTML = menuHTML;
            userMenu.onclick = function() {
                window.location.href = '个人中心.html';
            };
        }
        
        // 隐藏登录按钮
        const authButtons = document.querySelector('.auth-buttons');
        if (authButtons) {
            authButtons.style.display = 'none';
        }
    } else {
        // 显示登录按钮
        const authButtons = document.querySelector('.auth-buttons');
        if (authButtons) {
            authButtons.style.display = 'flex';
        }
        
        // 隐藏用户菜单
        const userMenu = document.querySelector('.user-menu');
        if (userMenu) {
            userMenu.style.display = 'none';
        }
    }
}

// 导航到页面
function navigateTo(page) {
    window.location.href = page;
}

// 添加商品到购物车
function addToCart(productId, productName, price, image) {
    let cart = JSON.parse(localStorage.getItem('cart') || '[]');
    
    const existingItem = cart.find(item => item.id === productId);
    if (existingItem) {
        existingItem.quantity += 1;
    } else {
        cart.push({
            id: productId,
            name: productName,
            price: price,
            image: image,
            quantity: 1
        });
    }
    
    localStorage.setItem('cart', JSON.stringify(cart));
    updateCartBadge();
    alert('商品已添加到购物车！');
}

// 更新购物车徽章
function updateCartBadge() {
    const cart = JSON.parse(localStorage.getItem('cart') || '[]');
    const totalItems = cart.reduce((sum, item) => sum + item.quantity, 0);
    const badge = document.querySelector('.cart-badge');
    if (badge) {
        if (totalItems > 0) {
            badge.textContent = totalItems;
            badge.style.display = 'flex';
        } else {
            badge.style.display = 'none';
        }
    }
}

// 页面加载时执行
document.addEventListener('DOMContentLoaded', function() {
    checkLoginStatus();
    updateCartBadge();
    
    // 设置当前导航项为活动状态
    const currentPage = window.location.pathname.split('/').pop();
    const navLinks = document.querySelectorAll('.nav-menu a');
    navLinks.forEach(link => {
        if (link.getAttribute('href') === currentPage || link.getAttribute('href').includes(currentPage.split('.')[0])) {
            link.classList.add('active');
        }
    });
});

