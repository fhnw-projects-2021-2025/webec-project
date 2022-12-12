const tableDatabases = document.getElementById("table-databases");
const tableUsers = document.getElementById("table-users");

const dialogDatabase = document.getElementById("dialog-database-detail");
const dialogUsers = document.getElementById("dialog-database-users");
const buttonDialogCancel = document.getElementById("button-dialog-cancel");
const buttonDialogClose = document.getElementById("button-dialog-close");
const buttonAddDatabase = document.getElementById("button-add-database");
const formDatabaseDetail = document.getElementById("form-database-detail");

const reloadGrid = async () => {
    const databases = await (await getRequest("api/databases")).json();
    const columnsKeys = ["sqlName", "server", "purpose", "createdOn", "updatedOn"];

    fillTable(tableDatabases, columnsKeys, databases, (tr, database) => {
        const buttonDelete = createActionButton("delete", "delete database",
            async () => {
                await deleteRequest(`api/databases/${database.id}/delete`);
                reloadGrid();
            }
        );

        const buttonEdit = createActionButton("edit", "edit database", () => openEditDialog(database.id));
        const buttonShowUsers = createActionButton("group", "show users",() => openUsersDialog(database.id))

        const span = document.createElement("span");
        span.appendChild(buttonDelete);
        span.appendChild(buttonEdit);
        span.appendChild(buttonShowUsers);

        const td = document.createElement("td");
        td.classList.add("action-column");
        td.appendChild(span);

        tr.appendChild(td);
    });
};

const openEditDialog = async (id) => {
    const data = await getRequest(`api/databases/${id}`);
    resetFormValidity(formDatabaseDetail);
    dialogDatabase.showModal();
    fillForm(formDatabaseDetail, await data.json());
};

const showPassword = async (id) => {
    // TODO load password from bitwarden
}

const openUsersDialog = async (id) => {
    const data = await (await getRequest(`api/databases/${id}/users`)).json();
    dialogUsers.showModal();
    const columnsKeys = ["displayName", "createdOn", "updatedOn"];
    fillTable(tableUsers, columnsKeys, data, (tr, user) => {
        const buttonShowPassword = document.createElement("button");
        buttonShowPassword.innerText = "key";
        buttonShowPassword.className = "button-show-password icon material-symbols-outlined";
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
        dialogDatabase.close();
        resetFormFields(formDatabaseDetail);
        reloadGrid();
    } else if (result.status === 400) {
        const validationMessages = await result.json();
        // todo: show backend validation messages
    }
});

registerFormValidationMessagePrinter();

await reloadGrid();