/* 网上书店系统 · 页面交互
   1. 表单提交失败后聚焦错误摘要
   2. 密码可见切换（aria-pressed 同步）
   3. 防重复提交
   4. 危险操作二次确认（data-confirm）
   5. Flash 提示自动淡出
*/
(function () {
    'use strict';

    function focusFormAlert() {
        var alert = document.querySelector('[data-form-alert]');
        if (alert) {
            alert.focus({ preventScroll: false });
        }
    }

    function initPasswordToggles() {
        var toggles = document.querySelectorAll('[data-password-toggle]');
        Array.prototype.forEach.call(toggles, function (button) {
            var inputId = button.getAttribute('aria-controls');
            var input = inputId ? document.getElementById(inputId) : null;
            if (!input) {
                return;
            }
            button.addEventListener('click', function () {
                var show = input.getAttribute('type') === 'password';
                input.setAttribute('type', show ? 'text' : 'password');
                button.setAttribute('aria-pressed', show ? 'true' : 'false');
                button.setAttribute('aria-label', show ? '隐藏密码' : '显示密码');
                input.focus();
            });
        });
    }

    function initSubmitOnce() {
        var forms = document.querySelectorAll('form[data-submit-once]');
        Array.prototype.forEach.call(forms, function (form) {
            form.addEventListener('submit', function () {
                var button = form.querySelector('button[type="submit"]');
                if (button) {
                    button.disabled = true;
                    button.textContent = '处理中…';
                }
            });
        });
    }

    function initConfirmActions() {
        var forms = document.querySelectorAll('form[data-confirm]');
        Array.prototype.forEach.call(forms, function (form) {
            form.addEventListener('submit', function (event) {
                var message = form.getAttribute('data-confirm');
                if (message && !window.confirm(message)) {
                    event.preventDefault();
                }
            });
        });
    }

    function initFlashAutoHide() {
        var items = document.querySelectorAll('.flash-item');
        Array.prototype.forEach.call(items, function (item) {
            window.setTimeout(function () {
                item.classList.add('is-hiding');
                window.setTimeout(function () {
                    if (item.parentNode) {
                        item.parentNode.removeChild(item);
                    }
                }, 400);
            }, 6000);
        });
    }

    function initActiveNav() {
        var path = window.location.pathname;
        if (path === '/' || document.querySelector('.nav-link.is-active')) {
            return;
        }
        var links = document.querySelectorAll('.nav-link');
        Array.prototype.forEach.call(links, function (link) {
            if (link.getAttribute('href') === path) {
                link.classList.add('is-active');
            }
        });
    }

    document.addEventListener('DOMContentLoaded', function () {
        focusFormAlert();
        initPasswordToggles();
        initSubmitOnce();
        initConfirmActions();
        initFlashAutoHide();
        initActiveNav();
    });
})();
