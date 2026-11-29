---
description: Status change routes
paths:
  - "**/api/**"
  - "**/application/**"
---

# Status routes

- **EVT-055** Status change route: `PATCH /<service>/internal/<resources>/{<resource>_key}` takes `<x>_status` and accepts only the allowed target statuses (a schema enum in `definitions/`).
- **EVT-056** A status change is accepted only from the allowed source status, otherwise 422 with the status-not-allowed exception.
- **EVT-057** The response carries only the key, the status and the fields tied to it, with no timestamps.
- **EVT-058** The status change route looks the item up by key with the lock (`findForUpdateBy<Key>`, the not-found exception answering 404) and check the source status before the option, inside the transaction.
- **EVT-059** Every change writes one `<x>_history` row with the old status.
