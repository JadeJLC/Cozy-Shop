export function pressEffect(target: EventTarget | null): void {
  if (!(target instanceof HTMLElement)) return;

  target.classList.add('pressed');
  setTimeout(() => target.classList.remove('pressed'), 150);
}

export function openRegisterForm(target: EventTarget | null, type: String) {
  if (type == 'SELLER') {
    console.log("Création d'un compte en mode vendeur par défaut");
  } else {
    console.log("Création d'un compte de base (mode client)");
  }
}
