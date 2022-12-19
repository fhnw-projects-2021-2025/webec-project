const tableServers = document.getElementById("table-servers");

const dialog = document.getElementById("dialog-server-detail");
const buttonDialogCancel = document.getElementById("button-dialog-cancel");
const buttonAddServer = document.getElementById("button-add-server");
const formServerDetail = document.getElementById("form-server-detail");

async function reloadGrid() {
  const servers = await (await getRequest("api/servers")).json();
  const columnsDefinitions = [
    "displayName",
    "connectionString",
    "numberOfDatabases",
    "createdOn",
    "updatedOn",
    (tr, server) => {
      const span = document.createElement("span");
      span.appendChild(
        createActionButton("link_off", "unlink server", async () => {
          await deleteRequest(`api/servers/${server.id}/delete`);
          reloadGrid();
        })
      );

      span.appendChild(
        createActionButton("edit", "edit server", () =>
          openEditDialog(server.id)
        )
      );

      const td = document.createElement("td");
      td.classList.add("action-column");
      td.appendChild(span);

      tr.appendChild(td);
    },
  ];

  fillTable(tableServers, columnsDefinitions, servers);
}

async function openEditDialog(id) {
  const data = await getRequest(`api/servers/${id}`);
  resetFormValidity(formServerDetail);
  dialog.showModal();
  fillForm(formServerDetail, await data.json());
}

dialog.addEventListener("close", () => {
  resetFormFields(formServerDetail);
  resetFormFields(formDatabaseDetail);
});

buttonAddServer.addEventListener("click", () => {
  resetFormValidity(formServerDetail);
  dialog.showModal();
});

buttonDialogCancel.addEventListener("click", () => {
  dialog.close();
  resetFormFields(formServerDetail);
});

formServerDetail.addEventListener("submit", (event) =>
  handleFormSubmit(
    event,
    async (value) => await postRequest(`api/servers/${value.id}/save`, value),
    async (value) => await putRequest("api/servers/create", value),
    () => {
      dialog.close();
      reloadGrid();
    }
  )
);

registerFormValidationMessagePrinter();

document.addEventListener("DOMContentLoaded", async () => await reloadGrid());
