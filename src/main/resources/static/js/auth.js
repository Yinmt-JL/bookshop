/* 登录 / 注册页交互：错误摘要聚焦、密码可见切换、防重复提交 */
(function () {
    'use strict';

    function focusFormAlert() {
        var alert = document.querySelector('[data-form-alert]');
        if (!alert) {
            return;
        }
        alert.focus({ preventScroll: false });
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
                var label = button.querySelector('[data-toggle-label]');
                if (label) {
                    label.textContent = show ? '隐藏密码' : '显示密码';
                }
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

    document.addEventListener('DOMContentLoaded', function () {
        focusFormAlert();
        initPasswordToggles();
        initSubmitOnce();
    });
})();
