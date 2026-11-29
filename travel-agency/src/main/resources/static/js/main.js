/* Voyara - vanilla JS behaviors (progressive enhancement only).
   Every critical flow works without this file. */
(function () {
    'use strict';

    /* ----- close dropdowns when clicking elsewhere ----- */
    document.addEventListener('click', function (e) {
        document.querySelectorAll('.nav-drop.open').forEach(function (drop) {
            if (!drop.contains(e.target)) drop.classList.remove('open');
        });
    });

    /* ----- hero slideshow (homepage) ----- */
    var slides = document.querySelectorAll('.hero-slide');
    if (slides.length > 1) {
        var current = 0;
        setInterval(function () {
            slides[current].classList.remove('is-live');
            current = (current + 1) % slides.length;
            slides[current].classList.add('is-live');
        }, 6000);
    }

    /* ----- auto-dismiss flash alerts ----- */
    document.querySelectorAll('.alert-success, .alert-info').forEach(function (el) {
        setTimeout(function () {
            el.style.transition = 'opacity 0.6s ease';
            el.style.opacity = '0';
            setTimeout(function () { el.remove(); }, 700);
        }, 6000);
    });

    /* ----- confirm dialogs on destructive forms ----- */
    document.querySelectorAll('form [data-confirm]').forEach(function (btn) {
        btn.closest('form').addEventListener('submit', function (e) {
            if (!window.confirm(btn.getAttribute('data-confirm'))) {
                e.preventDefault();
            }
        });
    });

    /* ----- filter selects auto-submit ----- */
    document.querySelectorAll('select[data-autosubmit]').forEach(function (sel) {
        sel.addEventListener('change', function () {
            if (sel.form) sel.form.submit();
        });
    });

    /* ----- gallery lightbox ----- */
    var lightbox = document.querySelector('.lightbox');
    if (lightbox) {
        var lbImg = lightbox.querySelector('img');
        document.querySelectorAll('.gallery-item').forEach(function (item) {
            item.addEventListener('click', function () {
                lbImg.src = item.getAttribute('data-full') || '';
                if (typeof lightbox.showModal === 'function') lightbox.showModal();
            });
        });
        var closeBtn = lightbox.querySelector('.lightbox-close');
        if (closeBtn) closeBtn.addEventListener('click', function () { lightbox.close(); });
        lightbox.addEventListener('click', function (e) {
            if (e.target === lightbox) lightbox.close();
        });
    }

    /* ----- traveler rows (booking checkout) ----- */
    var rowsWrap = document.getElementById('traveler-rows');
    if (rowsWrap) {
        function renumber() {
            var rows = rowsWrap.querySelectorAll('.traveler-row');
            rows.forEach(function (row, i) {
                var legend = row.querySelector('legend');
                if (legend) legend.textContent = 'Traveler ' + (i + 1);
                var removeBtn = row.querySelector('.row-remove');
                if (removeBtn) removeBtn.style.display = rows.length > 1 ? '' : 'none';
            });
        }
        rowsWrap.addEventListener('click', function (e) {
            if (e.target.classList.contains('row-remove')) {
                e.target.closest('.traveler-row').remove();
                renumber();
            }
        });
        var addBtn = document.getElementById('add-traveler');
        if (addBtn) {
            addBtn.addEventListener('click', function () {
                var first = rowsWrap.querySelector('.traveler-row');
                var clone = first.cloneNode(true);
                clone.querySelectorAll('input').forEach(function (inp) { inp.value = ''; });
                clone.querySelectorAll('select').forEach(function (s) { s.selectedIndex = 0; });
                rowsWrap.appendChild(clone);
                renumber();
            });
        }
        renumber();
    }

    /* ----- live quote on package page (server is the price authority) ----- */
    var widget = document.getElementById('book-widget');
    if (widget) {
        var packageId = widget.getAttribute('data-package-id');
        var quoteUrl = widget.getAttribute('data-quote-url') || '/api/quote';
        var depSel = document.getElementById('w-departure');
        var adSel = document.getElementById('w-adults');
        var chSel = document.getElementById('w-children');
        var fmt = function (n) {
            return '$' + Number(n).toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
        };
        function updateQuote() {
            if (!depSel || !depSel.value) return;
            var url = quoteUrl + '?packageId=' + encodeURIComponent(packageId) +
                '&departureId=' + encodeURIComponent(depSel.value) +
                '&adults=' + encodeURIComponent(adSel.value || 1) +
                '&children=' + encodeURIComponent(chSel.value || 0);
            fetch(url, { headers: { 'Accept': 'application/json' } })
                .then(function (r) { return r.ok ? r.json() : Promise.reject(r); })
                .then(function (q) {
                    var box = document.getElementById('quote-box');
                    if (!box) return;
                    box.querySelector('#q-adult').textContent = fmt(q.unitAdult);
                    var cnt = box.querySelector('#q-adult-count');
                    if (cnt) cnt.textContent = String(adSel.value || 1);
                    var childRow = box.querySelector('.qb-child');
                    childRow.hidden = !(Number(chSel.value) > 0);
                    box.querySelector('#q-child').textContent = fmt(q.unitChild) + ' × ' + chSel.value;
                    box.querySelector('#q-subtotal').textContent = fmt(q.subtotal);
                    box.querySelector('#q-taxes').textContent = fmt(q.taxes);
                    box.querySelector('#q-total').textContent = fmt(q.total);
                    if (!q.bookable && q.message) {
                        box.querySelector('.qb-note').textContent = q.message;
                    }
                })
                .catch(function () { /* keep server-rendered values */ });
        }
        if (depSel) depSel.addEventListener('change', updateQuote);
        if (adSel) adSel.addEventListener('change', updateQuote);
        if (chSel) chSel.addEventListener('change', updateQuote);
        updateQuote();
    }

    /* ----- admin: dynamic itinerary / departure rows ----- */
    function wireRowAdd(btnId, wrapId, tplId) {
        var btn = document.getElementById(btnId);
        var wrap = document.getElementById(wrapId);
        var tpl = document.getElementById(tplId);
        if (!btn || !wrap || !tpl) return;
        btn.addEventListener('click', function () {
            var existing = wrap.querySelectorAll('.row-box').length;
            var html = tpl.innerHTML.split('IDX').join(String(existing));
            var holder = document.createElement('div');
            holder.innerHTML = html;
            wrap.appendChild(holder.firstElementChild);
        });
    }
    wireRowAdd('add-itinerary', 'itinerary-rows', 'tpl-itinerary');
    wireRowAdd('add-departure', 'departure-rows', 'tpl-departure');

    /* ----- admin: row remove buttons ----- */
    document.addEventListener('click', function (e) {
        if (e.target.classList && e.target.classList.contains('row-remove')) {
            var box = e.target.closest('.row-box, fieldset');
            if (box) box.remove();
        }
    });
})();
