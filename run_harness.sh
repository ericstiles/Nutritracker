#!/usr/bin/env bash
set -euo pipefail

: "${REPO_HOME:?REPO_HOME not set — set it to /Users/wilder/repo/spec-kit/nutritracker}"
: "${HARNESS_REPO_DIR:?HARNESS_REPO_DIR not set — is direnv loaded (.envrc)?}"
: "${COLIMA_DOCKER_SOCK:?COLIMA_DOCKER_SOCK not set — is direnv loaded (.envrc)?}"

if ! colima status &>/dev/null; then
  echo "Error: colima is not running. Start it with 'colima start' and try again." >&2
  exit 1
fi

export DOCKER_HOST="unix://${COLIMA_DOCKER_SOCK}"
cd "${REPO_HOME}"

#DEFAULT_TASK="Add edit and delete functionality for local food list items. Users need in-app CRUD for FoodListItem now that local SQLite is the primary store (replacing Google Sheets management). Implement: (1) edit dialog/screen allowing the user to update name, default nutrition values, and default serving size for an existing FoodListItem; (2) delete action with confirmation for removing a FoodListItem; (3) wire both actions into the existing food list UI; (4) update SqliteFoodListRepository with update() and delete() methods; (5) add unit tests for the new repository methods and UI logic. If build compilation fails focus on addressing one file at a time to get it to compile. The best way may be to write a skeleton method or adding variables that don't do anything but address the compilation issue. Then when the tests start failing those can actively addressed one at a time."

#DEFAULT_TASK="On each meal blip screen there is significant space between the top green title bar where the data is shown and the table list of nutritional content. Reduce the space significantly so that everything moves the page up. This was just updated in a previous commit, but it was not enough. Continue to reduce the space."

DEFAULT_TASK="when a new food tiem is added to the list, that item is pushed externally to the food list in google sheets. It is not added to the existing list locally. It needs to be added to that list locally. Be sure to use TDD to start with the development process"

if [ "${1:-}" = "prompt" ]; then
  echo "${DEFAULT_TASK}"
  exit 0
elif [ $# -eq 0 ]; then
  printf 'Task [%s]: ' "${DEFAULT_TASK}"
  read -r USER_TASK
  TASK="${USER_TASK:-${DEFAULT_TASK}}"
  "${HARNESS_REPO_DIR}/.venv/bin/harness" run --force "${TASK}"
else
  "${HARNESS_REPO_DIR}/.venv/bin/harness" "$@"
fi
