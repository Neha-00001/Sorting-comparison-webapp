const algorithmSelect = document.getElementById("algorithm");
const sizeInput = document.getElementById("size");
const speedInput = document.getElementById("speed");
const customArrayInput = document.getElementById("customArray");
const runBtn = document.getElementById("runBtn");
const compareBtn = document.getElementById("compareBtn");
const shuffleBtn = document.getElementById("shuffleBtn");
const stopBtn = document.getElementById("stopBtn");
const sizeValue = document.getElementById("sizeValue");
const speedValue = document.getElementById("speedValue");
const statusText = document.getElementById("status");
const comparisonsText = document.getElementById("comparisons");
const swapsText = document.getElementById("swaps");
const timeComplexityText = document.getElementById("timeComplexity");
const spaceComplexityText = document.getElementById("spaceComplexity");
const comparisonResults = document.getElementById("comparisonResults");
const canvas = document.getElementById("chart");
const ctx = canvas.getContext("2d");

const complexityMap = {
    bubble: { time: "O(n^2)", space: "O(1)" },
    selection: { time: "O(n^2)", space: "O(1)" },
    insertion: { time: "O(n^2)", space: "O(1)" },
    merge: { time: "O(n log n)", space: "O(n)" },
    quick: { time: "O(n log n) average", space: "O(log n)" },
    heap: { time: "O(n log n)", space: "O(1)" }
};

let previewArray = createRandomArray(Number(sizeInput.value));
let animationId = null;
let stopped = false;

function createRandomArray(size) {
    return Array.from({ length: size }, () => 20 + Math.floor(Math.random() * 320));
}

function updateComplexity() {
    const complexity = complexityMap[algorithmSelect.value];
    timeComplexityText.textContent = complexity.time;
    spaceComplexityText.textContent = complexity.space;
}

function parseCustomArray() {
    const raw = customArrayInput.value.trim();
    if (!raw) {
        return null;
    }

    const values = raw
        .split(",")
        .map((part) => Number(part.trim()))
        .filter((value) => Number.isFinite(value))
        .map((value) => Math.max(1, Math.min(320, Math.floor(value))));

    return values.length ? values : null;
}

function drawFrame(frame) {
    const values = frame.values;
    const width = canvas.width;
    const height = canvas.height;
    const paddingX = 22;
    const paddingY = 18;
    const chartWidth = width - (paddingX * 2);
    const chartHeight = height - (paddingY * 2);
    const barWidth = Math.max(4, Math.floor(chartWidth / values.length));

    ctx.clearRect(0, 0, width, height);
    ctx.fillStyle = "#ffffff";
    ctx.fillRect(0, 0, width, height);

    values.forEach((value, index) => {
        const x = paddingX + (index * barWidth);
        const barHeight = Math.floor((value / 320) * (chartHeight - 8));
        const y = height - paddingY - barHeight;

        if (frame.sorted) {
            ctx.fillStyle = "#1f7a5c";
        } else if (index === frame.current1 || index === frame.current2) {
            ctx.fillStyle = "#d7263d";
        } else {
            ctx.fillStyle = "#1f2937";
        }

        ctx.fillRect(x, y, Math.max(2, barWidth - 2), barHeight);
    });

    comparisonsText.textContent = frame.comparisons;
    swapsText.textContent = frame.swaps;
}

function drawPreview() {
    drawFrame({
        values: previewArray,
        current1: -1,
        current2: -1,
        sorted: false,
        comparisons: 0,
        swaps: 0
    });
}

function setRunningState(isRunning) {
    runBtn.disabled = isRunning;
    compareBtn.disabled = isRunning;
    shuffleBtn.disabled = isRunning;
    algorithmSelect.disabled = isRunning;
    sizeInput.disabled = isRunning;
    customArrayInput.disabled = isRunning;
    stopBtn.disabled = !isRunning;
}

function playbackDelay() {
    return 110 - Number(speedInput.value);
}

async function animateFrames(frames) {
    stopped = false;
    setRunningState(true);

    for (const frame of frames) {
        if (stopped) {
            statusText.textContent = "Animation stopped.";
            break;
        }
        drawFrame(frame);
        await new Promise((resolve) => {
            animationId = window.setTimeout(resolve, playbackDelay());
        });
    }

    setRunningState(false);
    animationId = null;

    if (!stopped) {
        statusText.textContent = "Completed.";
    }
}

async function requestSort(algorithm, customArray = null) {
    const payload = customArray
        ? { algorithm, size: customArray.length, array: customArray }
        : { algorithm, size: Number(sizeInput.value) };

    const response = await fetch("/api/sort", {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(payload)
    });

    if (!response.ok) {
        throw new Error("Backend request failed");
    }

    return response.json();
}

function renderComparisonCards(results) {
    comparisonResults.innerHTML = "";
    if (!results.length) {
        return;
    }

    const winner = results.reduce((best, current) =>
        current.comparisons < best.comparisons ? current : best
    );

    results.forEach((result) => {
        const card = document.createElement("article");
        card.className = "comparison-card" + (result.algorithm === winner.algorithm ? " winner" : "");
        card.innerHTML = `
            <h3>${result.label}</h3>
            <p><strong>Comparisons:</strong> ${result.comparisons}</p>
            <p><strong>Swaps/Writes:</strong> ${result.swaps}</p>
            <p><strong>Frames:</strong> ${result.frames}</p>
            <p><strong>Time:</strong> ${result.time}</p>
            <p><strong>Space:</strong> ${result.space}</p>
        `;
        comparisonResults.appendChild(card);
    });
}

async function runSort() {
    statusText.textContent = "Requesting sorting frames from backend...";
    comparisonsText.textContent = "0";
    swapsText.textContent = "0";

    const algorithm = algorithmSelect.value;
    const customArray = parseCustomArray();

    try {
        const data = await requestSort(algorithm, customArray);
        statusText.textContent = `Running ${algorithmSelect.options[algorithmSelect.selectedIndex].text}...`;
        await animateFrames(data.frames);
    } catch (error) {
        setRunningState(false);
        statusText.textContent = "Could not reach backend. Start the Java server first.";
    }
}

async function compareAll() {
    const baseArray = parseCustomArray() || createRandomArray(Number(sizeInput.value));
    const algorithms = Object.keys(complexityMap);
    const labels = Object.fromEntries(
        Array.from(algorithmSelect.options).map((option) => [option.value, option.text])
    );

    statusText.textContent = "Comparing all algorithms on the same input...";
    comparisonResults.innerHTML = "";
    setRunningState(true);

    try {
        const results = [];
        for (const algorithm of algorithms) {
            const data = await requestSort(algorithm, baseArray);
            results.push({
                algorithm,
                label: labels[algorithm],
                comparisons: data.comparisons,
                swaps: data.swaps,
                frames: data.frames.length,
                time: complexityMap[algorithm].time,
                space: complexityMap[algorithm].space
            });
        }
        renderComparisonCards(results);
        statusText.textContent = "Comparison complete.";
    } catch (error) {
        statusText.textContent = "Comparison failed. Check that the backend is running.";
    } finally {
        setRunningState(false);
    }
}

sizeInput.addEventListener("input", () => {
    sizeValue.textContent = `${sizeInput.value} bars`;
    if (!customArrayInput.value.trim()) {
        previewArray = createRandomArray(Number(sizeInput.value));
    }
    drawPreview();
});

speedInput.addEventListener("input", () => {
    speedValue.textContent = `${speedInput.value}%`;
});

algorithmSelect.addEventListener("change", updateComplexity);

shuffleBtn.addEventListener("click", () => {
    previewArray = createRandomArray(Number(sizeInput.value));
    customArrayInput.value = "";
    statusText.textContent = "Preview shuffled.";
    comparisonsText.textContent = "0";
    swapsText.textContent = "0";
    drawPreview();
});

runBtn.addEventListener("click", runSort);
compareBtn.addEventListener("click", compareAll);

stopBtn.addEventListener("click", () => {
    stopped = true;
    if (animationId) {
        window.clearTimeout(animationId);
        animationId = null;
    }
    setRunningState(false);
    statusText.textContent = "Animation stopped.";
});

customArrayInput.addEventListener("input", () => {
    const customArray = parseCustomArray();
    if (customArray) {
        previewArray = customArray;
        sizeValue.textContent = `${customArray.length} bars`;
    } else {
        previewArray = createRandomArray(Number(sizeInput.value));
        sizeValue.textContent = `${sizeInput.value} bars`;
    }
    drawPreview();
});

updateComplexity();
drawPreview();
