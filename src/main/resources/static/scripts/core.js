const fillTable = (tableElement, columnsKeys, rows, customColumns) => {
  tableElement.getElementsByTagName("tbody")[0].innerHTML = "";
  rows.forEach((row) => {
    const tr = document.createElement("tr");

    columnsKeys.forEach((key) => {
      const td = document.createElement("td");
      td.innerText = row[key];
      tr.appendChild(td);
    });

    if (customColumns) {
      customColumns(tr, row);
    }
    tableElement.getElementsByTagName("tbody")[0].appendChild(tr);
  });
};

const fillForm = (formElement, data) => {
  Object.entries(data).forEach(([key, value]) => {
    const element = formElement.elements[key];
    element.value = value;
  });
};

const resetFormFields = (formElement) => {
  Object.values(formElement.elements).forEach((inputElement) => {
    inputElement.value = null;
  });
};

const resetFormValidity = (formElement) => {
  formElement
    .querySelectorAll(".error-message")
    .forEach((errorMessage) => (errorMessage.textContent = ""));
};

/**
 * prints the error message as a subline of the input field
 */
const registerFormValidationMessagePrinter = () => {
  document.querySelectorAll("input").forEach((input) => {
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
};

const createActionButton = (icon, tooltip, clickEventListener) => {
  const button = document.createElement("button");
  button.innerText = icon;
  button.title = tooltip;
  button.className = 'icon material-symbols-outlined';
  button.addEventListener("click", clickEventListener);
  return button;
}
