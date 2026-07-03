/**
 * Citizen Services & Grievance Redressal System
 * Main JavaScript
 */

document.addEventListener('DOMContentLoaded', function () {

  // ── Auto-dismiss flash alerts ──────────────────────────────────────────
  const alerts = document.querySelectorAll('.alert-dismissible.auto-dismiss');
  alerts.forEach(function (alert) {
    setTimeout(function () {
      const bsAlert = new bootstrap.Alert(alert);
      bsAlert.close();
    }, 4500);
  });

  // ── Active sidebar link ────────────────────────────────────────────────
  const currentPath = window.location.pathname;
  document.querySelectorAll('.sidebar .nav-link').forEach(function (link) {
    const href = link.getAttribute('href');
    if (href && currentPath.startsWith(href) && href !== '/') {
      link.classList.add('active');
    } else if (href === '/' && currentPath === '/') {
      link.classList.add('active');
    }
  });

  // ── Confirm destructive actions ────────────────────────────────────────
  document.querySelectorAll('[data-confirm]').forEach(function (el) {
    el.addEventListener('click', function (e) {
      const msg = el.getAttribute('data-confirm') || 'Are you sure?';
      if (!window.confirm(msg)) {
        e.preventDefault();
        e.stopPropagation();
      }
    });
  });

  // ── Tooltips ──────────────────────────────────────────────────────────
  const tooltipEls = document.querySelectorAll('[data-bs-toggle="tooltip"]');
  tooltipEls.forEach(function (el) {
    new bootstrap.Tooltip(el);
  });

  // ── Character counter for textareas ───────────────────────────────────
  document.querySelectorAll('textarea[maxlength]').forEach(function (ta) {
    const maxLen = parseInt(ta.getAttribute('maxlength'), 10);
    const counter = document.createElement('div');
    counter.className = 'form-text text-end';
    counter.textContent = '0 / ' + maxLen;
    ta.parentNode.appendChild(counter);
    ta.addEventListener('input', function () {
      const len = ta.value.length;
      counter.textContent = len + ' / ' + maxLen;
      counter.style.color = len > maxLen * 0.9 ? '#ef4444' : '#94a3b8';
    });
  });

  // ── File input label ──────────────────────────────────────────────────
  document.querySelectorAll('.custom-file-input').forEach(function (input) {
    input.addEventListener('change', function () {
      const label = this.nextElementSibling;
      if (label) {
        label.textContent = this.files.length > 1
          ? this.files.length + ' files selected'
          : (this.files[0] ? this.files[0].name : 'Choose file');
      }
    });
  });

  // ── Status badge color helper (called from inline scripts if needed) ──
  window.getStatusClass = function (status) {
    const map = {
      PENDING:      'bg-warning text-dark',
      SUBMITTED:    'bg-secondary',
      UNDER_REVIEW: 'bg-info',
      APPROVED:     'bg-success',
      REJECTED:     'bg-danger',
      OPEN:         'bg-danger',
      ASSIGNED:     'bg-warning text-dark',
      IN_PROGRESS:  'bg-info',
      RESOLVED:     'bg-success',
      CLOSED:       'bg-secondary',
      VERIFIED:     'bg-success',
      ESCALATED:    'bg-dark',
    };
    return map[status] || 'bg-secondary';
  };

  // ── Print page utility ────────────────────────────────────────────────
  document.querySelectorAll('.btn-print').forEach(function (btn) {
    btn.addEventListener('click', function () {
      window.print();
    });
  });

  // ── Auto-uppercase National ID input ─────────────────────────────────
  const nationalIdInput = document.getElementById('nationalIdNumber');
  if (nationalIdInput) {
    nationalIdInput.addEventListener('input', function () {
      this.value = this.value.toUpperCase();
    });
  }

  // ── Form validation feedback ───────────────────────────────────────────
  document.querySelectorAll('form.needs-validation').forEach(function (form) {
    form.addEventListener('submit', function (e) {
      if (!form.checkValidity()) {
        e.preventDefault();
        e.stopPropagation();
      }
      form.classList.add('was-validated');
    });
  });

  // ── Dashboard quick-search filter ────────────────────────────────────
  const searchInput = document.getElementById('tableSearch');
  if (searchInput) {
    searchInput.addEventListener('input', function () {
      const q = this.value.toLowerCase();
      document.querySelectorAll('table tbody tr').forEach(function (row) {
        row.style.display = row.textContent.toLowerCase().includes(q) ? '' : 'none';
      });
    });
  }

});
