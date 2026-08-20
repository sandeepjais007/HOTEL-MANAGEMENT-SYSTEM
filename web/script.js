function openRoomForm() {
    document.getElementById("roomForm").style.display = "block";
}

function closeRoomForm() {
    document.getElementById("roomForm").style.display = "none";
}

function addRoom() {

    let roomNumber = document.getElementById("roomNumber").value;
    let roomType = document.getElementById("roomType").value;
    let roomPrice = document.getElementById("roomPrice").value;

    if (roomNumber === "" || roomPrice === "") {
        alert("Please fill all required fields.");
        return;
    }

    alert(
        "Room " + roomNumber +
        " added successfully!"
    );

    closeRoomForm();
}