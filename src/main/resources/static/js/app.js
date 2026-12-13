// Small shared helpers. Business rules are never only here.
document.addEventListener('DOMContentLoaded', () => {
  // Prevent double submit on every form that moves money or confirms something.
  document.querySelectorAll('form[data-ed-confirm], form[data-ed-once]').forEach(form => {
    form.addEventListener('submit', () => {
      const btn = form.querySelector('button[type="submit"]');
      if (!btn || btn.disabled) return;
      btn.disabled = true;
      btn.insertAdjacentHTML('afterbegin',
        '<span class="spinner-border spinner-border-sm me-2" aria-hidden="true"></span>');
    });
  });
  // Clickable table rows: <tr data-href="/x/1">. Each row also keeps a real "View" link for keyboard users.
  document.querySelectorAll('tr[data-href]').forEach(row => row.addEventListener('click', e => {
    if (e.target.closest('a, button, input, select, textarea, label')) return;
    window.location.href = row.dataset.href;
  }));
  // Copy buttons: <button data-ed-copy="text">
  document.querySelectorAll('[data-ed-copy]').forEach(b => b.addEventListener('click', () => {
    navigator.clipboard && navigator.clipboard.writeText(b.dataset.edCopy);
  }));
});
