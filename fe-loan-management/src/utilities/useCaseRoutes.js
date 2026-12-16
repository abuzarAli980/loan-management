import { ref } from "vue";

export function getUseCasePath(title) {
  return `/${title.trim().toLowerCase().replace(/\s+/g, "-")}`;
}

export function launchUseCase(context, loader, fsmUrl, title) {
  const component = loader.component;
  const name = component?.name;
  if (!name) {
    throw new Error("Cannot launch a use case without its component name");
  }

  const router = context.$router;
  if (router.hasRoute(name)) {
    router.removeRoute(name);
  }
  router.addRoute({
    path: getUseCasePath(title),
    name,
    component,
    props: { fsmUrl },
    meta: {
      title: ref(""),
      killFsmOnClose: ref(true),
      hideSideNavMenu: true,
    },
  });
  return router.push({ name });
}
