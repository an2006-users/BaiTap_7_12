/**
 * Hàm dùng chung: gửi 1 request GraphQL bằng AJAX (jQuery) tới endpoint /graphql.
 * Trả về Promise chứa phần "data"; nếu server trả "errors" thì reject với thông báo lỗi.
 */
function gql(query, variables) {
	return new Promise(function (resolve, reject) {
		$.ajax({
			url: contextPath + 'graphql',
			type: 'POST',
			contentType: 'application/json',
			dataType: 'json',
			data: JSON.stringify({ query: query, variables: variables || {} }),
			success: function (res) {
				if (res.errors && res.errors.length) {
					reject(res.errors.map(function (e) { return e.message; }).join('\n'));
				} else {
					resolve(res.data);
				}
			},
			error: function (xhr) {
				reject('Lỗi kết nối server (' + xhr.status + ')');
			}
		});
	});
}

/** Định dạng tiền VND. */
function formatPrice(v) {
	return Number(v).toLocaleString('vi-VN') + ' ₫';
}

/** Chống XSS khi chèn chuỗi vào HTML. */
function esc(s) {
	return $('<div>').text(s == null ? '' : String(s)).html();
}

/** Thông báo nhỏ góc màn hình. */
function notify(message, type) {
	var el = $('<div class="toast align-items-center text-bg-' + (type || 'success') + ' border-0 mb-2" role="alert">'
		+ '<div class="d-flex"><div class="toast-body"></div>'
		+ '<button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast"></button></div></div>');
	el.find('.toast-body').text(message);
	$('#toastArea').append(el);
	var t = new bootstrap.Toast(el[0], { delay: 3000 });
	el.on('hidden.bs.toast', function () { el.remove(); });
	t.show();
}

/** Vẽ thanh phân trang Bootstrap; onPage(pageIndex) được gọi khi bấm. page bắt đầu từ 0. */
function renderPagination($ul, page, totalPages, onPage) {
	$ul.empty();
	if (totalPages <= 1) return;
	function item(label, target, disabled, active) {
		var li = $('<li class="page-item"></li>').toggleClass('disabled', disabled).toggleClass('active', active);
		var a = $('<a class="page-link" href="#"></a>').html(label);
		a.on('click', function (e) { e.preventDefault(); if (!disabled && !active) onPage(target); });
		return li.append(a);
	}
	$ul.append(item('&laquo;', page - 1, page === 0, false));
	var start = Math.max(0, page - 2), end = Math.min(totalPages - 1, page + 2);
	for (var i = start; i <= end; i++) $ul.append(item(i + 1, i, false, i === page));
	$ul.append(item('&raquo;', page + 1, page >= totalPages - 1, false));
}
