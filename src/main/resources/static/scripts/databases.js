const tableDatabases = document.getElementById("table-databases");

const dialog = document.getElementById("dialog-database-detail");
const buttonDialogCancel = document.getElementById("button-dialog-cancel");
const buttonAddDatabase = document.getElementById("button-add-database");
const formDatabaseDetail = document.getElementById("form-database-detail");

const reloadGrid = async () => {
    const databases = await (await getRequest("api/databases")).json();
    const columnsKeys = ["sqlName", "server", "purpose", "createdOn", "updatedOn"];

    fillTable(tableDatabases, columnsKeys, databases, (tr, database) => {
        const buttonDelete = document.createElement("button");
        buttonDelete.innerText = "link_off";
        buttonDelete.title = "delete database";
        buttonDelete.className =
            "button-delete-database icon material-symbols-outlined";
        buttonDelete.addEventListener("click", async () => {
            await deleteRequest(`api/databases/${database.id}/delete`);
            reloadGrid();
        });

        const buttonEdit = document.createElement("button");
        buttonEdit.innerText = "edit";
        buttonEdit.className = "button-edit-database icon material-symbols-outlined";
        buttonEdit.addEventListener("click", () => openEditDialog(database.id));

        const span = document.createElement("span");
        span.appendChild(buttonDelete);
        span.appendChild(buttonEdit);

        const td = document.createElement("td");
        td.classList.add("action-column");
        td.appendChild(span);

        tr.appendChild(td);
    });
};

const openEditDialog = async (id) => {
    const data = await getRequest(`api/databases/${id}`);
    resetFormValidity(formDatabaseDetail);
    dialog.showModal();
    fillForm(formDatabaseDetail, await data.json());
};

buttonAddDatabase.addEventListener("click", () => {
    resetFormValidity(formDatabaseDetail);
    dialog.showModal();
});

buttonDialogCancel.addEventListener("click", () => {
    dialog.close();
    resetFormFields(formDatabaseDetail);
});

formDatabaseDetail.addEventListener("submit", async (event) => {
    event.preventDefault();

    if (event.submitter.getAttribute("type") !== "submit") {
        // avoid saving when clicking on cancel button
        return;
    }

    const data = new FormData(event.target);
    const value = Object.fromEntries(data.entries());
    let result;
    if (value.id) {
        result = await postRequest(`api/databases/${value.id}/save`, value);
    } else {
        result = await putRequest("api/databases/create", value);
    }
    if (result.ok) {
        dialog.close();
        resetFormFields(formDatabaseDetail);
        reloadGrid();
    } else if (result.status === 400) {
        const validationMessages = await result.json();
        // todo: show backend validation messages
    }
});

registerFormValidationMessagePrinter();

await reloadGrid();