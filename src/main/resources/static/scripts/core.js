/**
 * @param {*} tableElement HTMLTableElement
 * @param {*} columnsDefinitions is an array where each element represents either a key to resolve the cell's content (rows[key])
 * or a function for custom rendering the content by the given tr and row as parameters
 * @param {*} rows datasource of the table
 */
function fillTable(tableElement, columnsDefinitions, rows) {
  tableElement.getElementsByTagName("tbody")[0].innerHTML = "";
  rows.forEach((row) => {
    const tr = document.createElement("tr");

    columnsDefinitions.forEach((columnsDefinition, i) => {
      if (typeof columnsDefinition === "function") {
        columnsDefinition(tr, row);
      } else {
        const td = document.createElement("td");
        td.setAttribute(
          "data-label",
          tableElement
            .getElementsByTagName("thead")[0]
            .getElementsByTagName("th")[i].innerText
        );
        td.innerText = row[columnsDefinition];
        tr.appendChild(td);
      }
    });
    tableElement.getElementsByTagName("tbody")[0].appendChild(tr);
  });
}

function fillForm(formElement, data) {
  Object.entries(data).forEach(([key, value]) => {
    const element = formElement.elements[key];
    element.value = value;
  });
}

function resetFormFields(formElement) {
  Object.values(formElement.elements).forEach((inputElement) => {
    inputElement.value = null;
  });
}

function resetFormValidity(formElement) {
  formElement
    .querySelectorAll(".error-message")
    .forEach((errorMessage) => (errorMessage.textContent = ""));
  const formResponseMessageWrapper = document.getElementById(
    "form-response-message-wrapper"
  );
  formResponseMessageWrapper.innerHTML = "";
}

/**
 * prints the error message as a subline of the input field
 */
function registerFormValidationMessagePrinter() {
  [
    ...document.querySelectorAll("input"),
    ...document.querySelectorAll("select"),
  ].forEach((input) => {
    input.addEventListener("blur", (event) => {
      event.target.parentElement.getElementsByClassName(
        "error-message"
      )[0].textContent = event.target.validationMessage;
    });
    input.addEventListener("change", (event) => {
      event.target.parentElement.getElementsByClassName(
        "error-message"
      )[0].textContent = event.target.validationMessage;
    });
  });
}

function createActionButton(icon, tooltip, clickEventListener) {
  const button = document.createElement("button");
  button.innerText = icon;
  button.title = tooltip;
  button.className = "icon material-symbols-outlined";
  button.addEventListener("click", clickEventListener);
  return button;
}

async function handleFormSubmit(
  event,
  postRequest,
  putRequest,
  successCallback,
  errorCallback
) {
  event.preventDefault();

  const formResponseMessageWrapper = document.getElementById(
    "form-response-message-wrapper"
  );
  formResponseMessageWrapper.innerHTML = "";

  if (event.submitter.getAttribute("type") !== "submit") {
    // avoid saving when clicking on cancel button
    return;
  }

  const data = new FormData(event.target);
  const value = Object.fromEntries(data.entries());

  const result = value.id ? await postRequest(value) : await putRequest(value);

  if (result.ok) {
    resetFormFields(event.target);
    successCallback?.();
  } else if (result.status === 400) {
    const validationMessages = await result.json();
    const ul = document.createElement("ul");

    Object.entries(validationMessages).forEach(([key, messages]) => {
      const li = document.createElement("li");
      li.textContent = key;
      ul.appendChild(li);

      messages.forEach((message) => {
        const ulInner = document.createElement("ul");
        const liInner = document.createElement("li");
        liInner.textContent = message;
        ulInner.appendChild(liInner);
        li.appendChild(ulInner);
      });
    });

    formResponseMessageWrapper.appendChild(ul);

    errorCallback?.();
  }
}
