const form = document.querySelector("#comment-form");
const textBox = document.querySelector("#text");
const button = form.querySelector("button");
const statusLine = document.querySelector("#status");

async function fetchJson(url, options) {
  const response = await fetch(url, options);
  if (!response.ok) {
    throw new Error(`${url} returned ${response.status}`);
  }
  return response.json();
}

// textContent, not innerHTML: comments are user input.
function elementWithText(tag, text) {
  const element = document.createElement(tag);
  element.textContent = text;
  return element;
}

function ticketRow({ priority, category, title, summary }) {
  const row = document.createElement("tr");
  const values = [priority, category, title, summary];
  row.append(...values.map((value) => elementWithText("td", value)));
  return row;
}

function showTickets(tickets) {
  const rows = tickets.map(ticketRow);
  document.querySelector("#tickets").replaceChildren(...rows);
}

function showComments(comments) {
  const items = comments.map(({ text }) => elementWithText("li", text));
  document.querySelector("#comments").replaceChildren(...items);
}

async function refresh() {
  const [tickets, comments] = await Promise.all([
    fetchJson("/tickets"),
    fetchJson("/comments"),
  ]);
  showTickets(tickets);
  showComments(comments);
}

async function submitComment() {
  await fetchJson("/comments", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ text: textBox.value }),
  });
  form.reset();
  await refresh();
}

function showError(error) {
  statusLine.textContent = error.message;
}

form.addEventListener("submit", async (event) => {
  event.preventDefault();
  button.disabled = true;
  statusLine.textContent = "Analyzing...";
  try {
    await submitComment();
    statusLine.textContent = "Saved.";
  } catch (error) {
    showError(error);
  } finally {
    button.disabled = false;
  }
});

refresh().catch(showError);
