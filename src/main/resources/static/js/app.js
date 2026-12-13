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
  // Copy buttons: <button data-ed-copy="text">
  document.querySelectorAll('[data-ed-copy]').forEach(b => b.addEventListener('click', () => {
    navigator.clipboard && navigator.clipboard.writeText(b.dataset.edCopy);
  }));
});
