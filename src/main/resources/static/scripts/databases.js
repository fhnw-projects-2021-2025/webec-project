const tableDatabases = document.getElementById("table-databases");
const tableUsers = document.getElementById("table-users");

const dialogDatabase = document.getElementById("dialog-database-detail");
const dialogUsers = document.getElementById("dialog-database-users");
const buttonDialogCancel = document.getElementById("button-dialog-cancel");
const buttonDialogClose = document.getElementById("button-dialog-close");
const buttonAddDatabase = document.getElementById("button-add-database");
const formDatabaseDetail = document.getElementById("form-database-detail");

async function reloadGrid() {
  const databases = await (await getRequest("api/databases")).json();
  const columnsDefinitions = [
    "sqlName",
    "server",
    (tr, database) => {
      const span = document.createElement("span");
      span.classList.add("badge");
      span.classList.add(database.purpose);
      span.innerText = database.purpose;
      const td = document.createElement("td");
      td.setAttribute("data-label", "Purpose");
      td.appendChild(span);
      tr.appendChild(td);
    },
    "createdOn",
    "updatedOn",
    (tr, database) => {
      const buttonDelete = createActionButton(
        "delete",
        "delete database",
        async () => {
          await deleteRequest(`api/databases/${database.id}/delete`);
          reloadGrid();
        }
      );

      const buttonEdit = createActionButton("edit", "edit database", () =>
        openEditDialog(database.id)
      );
      const buttonShowUsers = createActionButton("group", "show users", () =>
        openUsersDialog(database.id)
      );

      const span = document.createElement("span");
      span.appendChild(buttonDelete);
      span.appendChild(buttonEdit);
      span.appendChild(buttonShowUsers);

      const td = document.createElement("td");
      td.classList.add("action-column");
      td.appendChild(span);

      tr.appendChild(td);
    },
  ];

  fillTable(tableDatabases, columnsDefinitions, databases);
}

async function openEditDialog(id) {
  const data = await getRequest(`api/databases/${id}`);
  resetFormValidity(formDatabaseDetail);
  dialogDatabase.showModal();
  fillForm(formDatabaseDetail, await data.json());
}

dialog.addEventListener("close", () => {
  resetFormFields(formServerDetail);
  resetFormFields(formDatabaseDetail);
});

function showPassword(id) {
  // TODO load password from bitwarden
}

async function openUsersDialog(id) {
  const data = await (await getRequest(`api/databases/${id}/users`)).json();
  dialogUsers.showModal();
  const columnsKeys = ["displayName", "createdOn", "updatedOn"];
  fillTable(tableUsers, columnsKeys, data, (tr, user) => {
    const buttonShowPassword = document.createElement("button");
    buttonShowPassword.innerText = "key";
    buttonShowPassword.className =
      "button-show-password icon material-symbols-outlined";
    buttonShowPassword.addEventListener("click", () => showPassword(user.id));

    const span = document.createElement("span");
    span.appendChild(buttonShowPassword);

    const td = document.createElement("td");
    td.classList.add("action-column");
    td.appendChild(span);

    tr.appendChild(td);
  });
}

buttonAddDatabase.addEventListener("click", () => {
  resetFormValidity(formDatabaseDetail);
  dialogDatabase.showModal();
});

buttonDialogCancel.addEventListener("click", () => {
  dialogDatabase.close();
  resetFormFields(formDatabaseDetail);
});

buttonDialogClose.addEventListener("click", () => {
  dialogUsers.close();
});

formDatabaseDetail.addEventListener("submit", (event) =>
  handleFormSubmit(
    event,
    async (value) => await postRequest(`api/databases/${value.id}/save`, value),
    async (value) => await putRequest("api/databases/create", value),
    () => {
      dialogDatabase.close();
      reloadGrid();
    }
  )
);

registerFormValidationMessagePrinter();

document.addEventListener("DOMContentLoaded", async () => await reloadGrid());
