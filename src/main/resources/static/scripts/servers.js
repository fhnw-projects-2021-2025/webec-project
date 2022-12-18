const tableServers = document.getElementById("table-servers");

const dialog = document.getElementById("dialog-server-detail");
const buttonDialogCancel = document.getElementById("button-dialog-cancel");
const buttonAddServer = document.getElementById("button-add-server");
const formServerDetail = document.getElementById("form-server-detail");

async function reloadGrid() {
  const servers = await (await getRequest("api/servers")).json();
  const columnsKeys = [
    "displayName",
    "connectionString",
    "numberOfDatabases",
    "createdOn",
    "updatedOn",
  ];

  fillTable(tableServers, columnsKeys, servers, (tr, server) => {
    const buttonDelete = createActionButton(
      "link_off",
      "unlink server",
      async () => {
        await deleteRequest(`api/servers/${server.id}/delete`);
        reloadGrid();
      }
    );

    const buttonEdit = createActionButton("edit", "edit server", () =>
      openEditDialog(server.id)
    );

    const span = document.createElement("span");
    span.appendChild(buttonDelete);
    span.appendChild(buttonEdit);

    const td = document.createElement("td");
    td.classList.add("action-column");
    td.appendChild(span);

    tr.appendChild(td);
  });
}

async function openEditDialog(id) {
  const data = await getRequest(`api/servers/${id}`);
  resetFormValidity(formServerDetail);
  dialog.showModal();
  fillForm(formServerDetail, await data.json());
}

buttonAddServer.addEventListener("click", () => {
  resetFormValidity(formServerDetail);
  dialog.showModal();
});

buttonDialogCancel.addEventListener("click", () => {
  dialog.close();
  resetFormFields(formServerDetail);
});

formServerDetail.addEventListener("submit", async (event) => {
  event.preventDefault();

  if (event.submitter.getAttribute("type") !== "submit") {
    // avoid saving when clicking on cancel button
    return;
  }

  const data = new FormData(event.target);
  const value = Object.fromEntries(data.entries());
  let result;
  if (value.id) {
    result = await postRequest(`api/servers/${value.id}/save`, value);
  } else {
    result = await putRequest("api/servers/create", value);
  }
  if (result.ok) {
    dialog.close();
    resetFormFields(formServerDetail);
    reloadGrid();
  } else if (result.status === 400) {
    const validationMessages = await result.json();
    // todo: show backend validation messages
  }
});

registerFormValidationMessagePrinter();

document.addEventListener("DOMContentLoaded", async () => await reloadGrid());
