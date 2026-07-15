function switchTab(tabId) {
    // 1. Ẩn toàn bộ các khối nội dung tab đang mở
    const contents = document.querySelectorAll('.tab-content');
    contents.forEach(content => {
        content.classList.add('hidden');
    });

    // 2. Gỡ bỏ class 'active' của tất cả các nút bấm menu bên trái
    const buttons = document.querySelectorAll('.menu-item');
    buttons.forEach(btn => {
        btn.classList.remove('active');
    });

    // 3. Hiển thị đúng tab nội dung tương ứng được bấm chọn
    const activeTab = document.getElementById(`tab-${tabId}`);
    if (activeTab) {
        activeTab.classList.remove('hidden');
    }

    // 4. Bật highlight 'active' cho nút bấm hiện tại ở Menu bên trái
    const activeButton = document.getElementById(`btn-${tabId}`);
    if (activeButton) {
        activeButton.classList.add('active');

        // 5. Cập nhật động tiêu đề trên thanh Top Bar
        const headerTitle = document.getElementById('header-title');
        if (headerTitle) {
            const spanText = activeButton.querySelector('.item-content span');
            if (spanText) {
                headerTitle.innerText = spanText.innerText;
            }
        }
    }
}