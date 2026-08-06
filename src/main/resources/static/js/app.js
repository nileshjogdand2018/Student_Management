document.addEventListener('DOMContentLoaded', () => {
  const sidebar = document.getElementById('sidebar');
  const sidebarToggle = document.getElementById('sidebarToggle');
  const deleteModal = document.getElementById('deleteModal');
  const deleteConfirmBtn = document.getElementById('deleteConfirmBtn');
  const deleteTarget = document.getElementById('deleteTarget');
  const photoInput = document.getElementById('studentPhoto');
  const photoPreview = document.getElementById('photoPreview');
  const searchInput = document.getElementById('studentSearch');
  const courseFilter = document.getElementById('courseFilter');
  const statusFilter = document.getElementById('statusFilter');
  const tableRows = document.querySelectorAll('.student-row');
  const forms = document.querySelectorAll('form[data-validate="true"]');

  if (sidebar && sidebarToggle) {
    sidebarToggle.addEventListener('click', () => {
      sidebar.classList.toggle('show');
    });
  }

  document.querySelectorAll('[data-bs-toggle="tooltip"]').forEach((el) => {
    new bootstrap.Tooltip(el);
  });

  document.querySelectorAll('.delete-action').forEach((btn) => {
    btn.addEventListener('click', () => {
      const name = btn.getAttribute('data-name') || 'this student';
      if (deleteTarget) {
        deleteTarget.textContent = name;
      }
      if (deleteConfirmBtn) {
        deleteConfirmBtn.dataset.name = name;
      }
    });
  });

  if (deleteModal) {
    deleteModal.addEventListener('shown.bs.modal', () => {
      deleteConfirmBtn?.focus();
    });
  }

  if (photoInput && photoPreview) {
    photoInput.addEventListener('change', (event) => {
      const file = event.target.files?.[0];
      if (!file) {
        return;
      }
      const reader = new FileReader();
      reader.onload = (e) => {
        photoPreview.src = e.target?.result;
      };
      reader.readAsDataURL(file);
    });
  }

  if (searchInput || courseFilter || statusFilter) {
    const applyFilters = () => {
      const searchText = (searchInput?.value || '').toLowerCase().trim();
      const courseValue = (courseFilter?.value || '').toLowerCase();
      const statusValue = (statusFilter?.value || '').toLowerCase();

      tableRows.forEach((row) => {
        const text = row.textContent.toLowerCase();
        const course = row.getAttribute('data-course')?.toLowerCase() || '';
        const status = row.getAttribute('data-status')?.toLowerCase() || '';
        const matchesSearch = !searchText || text.includes(searchText);
        const matchesCourse = !courseValue || course.includes(courseValue);
        const matchesStatus = !statusValue || status === statusValue;
        row.style.display = matchesSearch && matchesCourse && matchesStatus ? '' : 'none';
      });
    };

    [searchInput, courseFilter, statusFilter].forEach((element) => {
      element?.addEventListener('input', applyFilters);
      element?.addEventListener('change', applyFilters);
    });
  }

  forms.forEach((form) => {
    form.addEventListener('submit', (event) => {
      const requiredFields = form.querySelectorAll('[data-required="true"]');
      let valid = true;

      requiredFields.forEach((field) => {
        const value = field.value?.trim();
        if (!value) {
          valid = false;
          field.classList.add('is-invalid');
        } else {
          field.classList.remove('is-invalid');
        }
      });

      if (!valid) {
        event.preventDefault();
        const firstInvalid = form.querySelector('.is-invalid');
        firstInvalid?.focus();
      }
    });
  });
});
