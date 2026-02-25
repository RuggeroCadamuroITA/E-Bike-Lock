#ifndef WEBPAGE_H
#define WEBPAGE_H

const char webpage[] PROGMEM = R"rawliteral(
<!DOCTYPE html>
<html>
<head>
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>E-BIKE SECURITY</title>

<style>
@import url('https://fonts.googleapis.com/css2?family=Orbitron:wght@400;600&display=swap');

body{
    margin:0;
    font-family:'Orbitron', sans-serif;
    background: radial-gradient(circle at top, #0f2027, #0b0f14);
    color:#00f7ff;
    text-align:center;
}

.container{
    padding:30px 20px;
}

h1{
    font-size:28px;
    margin-bottom:10px;
    letter-spacing:2px;
}

.card{
    background: rgba(0,0,0,0.5);
    border:1px solid #00f7ff55;
    border-radius:15px;
    padding:20px;
    margin:20px auto;
    max-width:400px;
    box-shadow:0 0 20px #00f7ff33;
    backdrop-filter: blur(10px);
}

.status{
    font-size:20px;
    margin:15px 0;
}

.locked{
    color:#ff3b3b;
    text-shadow:0 0 10px #ff0000;
}

.unlocked{
    color:#00ff9d;
    text-shadow:0 0 10px #00ff9d;
}

button{
    margin:10px;
    padding:15px 25px;
    font-size:16px;
    border:none;
    border-radius:8px;
    cursor:pointer;
    transition:0.3s;
    font-family:'Orbitron', sans-serif;
}

.btn-lock{
    background:#ff0033;
    color:white;
    box-shadow:0 0 15px #ff0033aa;
}

.btn-unlock{
    background:#00ff9d;
    color:black;
    box-shadow:0 0 15px #00ff9daa;
}

button:hover{
    transform:scale(1.05);
    opacity:0.9;
}

.footer{
    margin-top:30px;
    font-size:12px;
    opacity:0.5;
}

.glow{
    animation: glow 2s infinite alternate;
}

@keyframes glow{
    from{ text-shadow:0 0 5px #00f7ff; }
    to{ text-shadow:0 0 20px #00f7ff; }
}
</style>
</head>

<body>

<div class="container">

<h1 class="glow">E-BIKE SECURITY SYSTEM</h1>

<!-- BATTERY LOCK -->
<div class="card">
    <h2>🔋 BATTERY LOCK</h2>
    <div class="status">Stato: 
        <span id="batteryState">---</span>
    </div>
    <button class="btn-lock" onclick="lockBattery()">BLOCCA</button>
    <button class="btn-unlock" onclick="unlockBattery()">SBLOCCA</button>
</div>

<!-- REAR WHEEL LOCK -->
<div class="card">
    <h2>🛞 REAR WHEEL LOCK</h2>
    <div class="status">Stato: 
        <span id="wheelState">---</span>
    </div>
    <button class="btn-lock" onclick="lockWheel()">BLOCCA</button>
    <button class="btn-unlock" onclick="unlockWheel()">SBLOCCA</button>
</div>

<div class="footer">
ESP32 E-BIKE Smart Control
</div>

</div>

<script>

function updateStates(){
    fetch("/state_battery")
    .then(r => r.text())
    .then(data => {
        const el = document.getElementById("batteryState");
        el.innerText = data;
        el.className = data.includes("BLOCCATO") ? "locked" : "unlocked";
    });

    fetch("/state_wheel")
    .then(r => r.text())
    .then(data => {
        const el = document.getElementById("wheelState");
        el.innerText = data;
        el.className = data.includes("BLOCCATO") ? "locked" : "unlocked";
    });
}

function lockBattery(){ fetch("/lock_battery").then(updateStates); }
function unlockBattery(){ fetch("/unlock_battery").then(updateStates); }

function lockWheel(){ fetch("/lock_wheel").then(updateStates); }
function unlockWheel(){ fetch("/unlock_wheel").then(updateStates); }

setInterval(updateStates, 1000);
updateStates();

</script>

</body>
</html>
)rawliteral";

#endif