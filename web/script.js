async function addTask() {

    let input = document.getElementById("taskInput");
    let task = input.value;

    if (task.trim() === "") {
        alert("Please enter a task");
        return;
    }

    let response = await fetch("/add?task=" + encodeURIComponent(task));

    let result = await response.text();

    alert(result);

    input.value = "";

    loadTasks();
}


async function loadTasks() {

    let response = await fetch("/tasks");

    let tasks = await response.json();

    let taskList = document.getElementById("taskList");

    taskList.innerHTML = "";

    tasks.forEach(function(task) {

        let li = document.createElement("li");

        li.innerHTML =
            "<span>" + task + "</span>" +
            "<button onclick=\"deleteTask('" +
            task.replace(/'/g, "\\'") +
            "')\">Delete</button>";

        taskList.appendChild(li);
    });
}


async function deleteTask(task) {

    let response = await fetch(
        "/delete?task=" + encodeURIComponent(task)
    );

    let result = await response.text();

    alert(result);

    loadTasks();
}


loadTasks();