### Compatibility
* Updated JEI integration for JEI 11.81.0, which is now the minimum version when JEI is installed.
* Supported JEI recipe extras, like scrolling grids, widgets, and input handlers.
* EMI now informs JEI's recipe transfer listeners when filling recipes, restoring Polymorph's recipe selection with Polymorph 0.46.7.

### Tweaks
* Adjusted mixin notification logging to properly avoid printing when empty.

### Fixes
* Fix inconsistent crashes due to mixin order, typically on Fabric 1.19.2 or 1.20.1 #1171
* Fixed double applications of self-mutation mixins