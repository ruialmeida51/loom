# Navigation

Adapted from Plannot `ai/PATTERNS_NAVIGATION.md`.

A Host owns a Navigator, its serializable typed routes and, per route, the ViewModel and the sheet
controller. Something without a navigator is a Page, a Screen or a component, not a Host. A `…Page` in
`navigation/page` is a destination with its own ViewModel or sheets whose wiring would crowd its Host, or
that two Hosts show: toolbar, ViewModel, sheets and Screen, with callbacks instead of the Navigator. What
is no destination but owns a sheet, as `TaskSheetsLayout` and `StartupConsent` do, is a component. Each page owns its
Screen/contract/VM and loads its own data; ordinary filters and create/edit variants can share a form.
An `…HostViewModel` holds only what crosses pages, such as a sheet opened from two of them or what a
closed form reports. `Register…BottomSheets` in `navigation/bottomsheet` registers a page's sheets, and
`HandleBottomSheet` opens the one its state asks for; a plain date or month picker is opened directly.
A page that saves without a sheet over it sets `backEnabled` and `BusyNavigationGuard`, because leaving
it ends its ViewModel and the write with it. Redirects (a notification, another tab) are a
typed `RedirectTo` in VM state: a private `HandleRedirects` navigates and reports it as handled.
Use HorizontalSlideNavDisplay within feature flows and DefaultNavDisplay for peer roots.
The place survives the system closing the app, so nothing above a Host may be keyed by an object that is new in every
process (a graph, a ViewModel): key by the values it was built from, as PortalHost does with the household's details.
A choice of view inside a page, such as a tab, is `rememberSaveable`; one that its ViewModel also needs lives only
in that ViewModel, through `SavedStateHandle`. RestoredPlaceUiTest shows how to test it.
System/predictive Back and toolbar Back use the same direction. Back on peer roots returns Home;
only Home exits. Sheet cancel/Back never commits a draft or removes the parent form.
Close a sheet before navigating. Insets belong to the host toolbar/scaffold and are consumed once.
