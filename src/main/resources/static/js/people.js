// place each menu beside its ⋮ button
document.querySelectorAll('.rowMenu').forEach(menu => {
    menu.addEventListener('toggle', e => {
        if (e.newState !== 'open') return;
        const box = document.querySelector(`[popovertarget="${menu.id}"]`).getBoundingClientRect();
        let top = box.bottom + 4;
        if (top + menu.offsetHeight > window.innerHeight) top = box.top - menu.offsetHeight - 4;
        menu.style.top = `${top}px`;
        menu.style.left = `${box.right - menu.offsetWidth}px`;
    });
});

// "View more" closes the menu and opens the modal
document.querySelectorAll('.viewBtn').forEach(button => {
    button.addEventListener('click', () => {
        button.closest('.rowMenu').hidePopover();
        document.getElementById(button.dataset.dialog).showModal();
    });
});

// clicking the dark area closes the modal
document.querySelectorAll('.details').forEach(dialog => {
    dialog.addEventListener('click', e => {
        if (e.target === dialog) dialog.close();
    });
});