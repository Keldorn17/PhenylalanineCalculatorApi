document.addEventListener('DOMContentLoaded', () => {
  const form = document.getElementById('kc-register-form');
  const checkbox = document.getElementById('termsAccepted');
  const errorBox = document.getElementById('phe-terms-error');

  if (!form || !checkbox) {
    return;
  }

  const submitBtn = form.querySelector('#kc-form-buttons input[type="submit"], #kc-form-buttons button[type="submit"]');

  const syncState = () => {
    if (submitBtn) {
      submitBtn.disabled = !checkbox.checked;
    }
    if (checkbox.checked) {
      checkbox.setAttribute('aria-invalid', 'false');
      if (errorBox) {
        errorBox.hidden = true;
      }
    }
  };

  syncState();
  checkbox.addEventListener('change', syncState);

  form.addEventListener('submit', (event) => {
    if (!checkbox.checked) {
      event.preventDefault();
      checkbox.setAttribute('aria-invalid', 'true');
      if (errorBox) {
        errorBox.hidden = false;
      }
      checkbox.focus();
    }
  });
});
