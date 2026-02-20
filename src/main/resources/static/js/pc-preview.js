const SCALE = 0.003;
const SOURCES = [
  "https://cdn.jsdelivr.net/npm/three@0.165.0/build/three.module.js",
  "https://unpkg.com/three@0.165.0/build/three.module.js",
  "https://esm.sh/three@0.165.0"
];
const ORDER = ["CASE", "MOTHERBOARD", "PSU", "CPU", "RAM", "GPU", "STORAGE"];
const RANK = ORDER.reduce((acc, c, i) => {
  acc[c] = i;
  return acc;
}, {});
const COLORS = {
  CASE: 0x5a6f8f,
  MOTHERBOARD: 0x4e7f66,
  CPU: 0xb26d4d,
  RAM: 0x6e60b0,
  GPU: 0x5b8fb2,
  PSU: 0x6d6d6d,
  STORAGE: 0x8b6f4f
};
const LABELS = {
  CASE: "Корпус",
  MOTHERBOARD: "Материнская плата",
  CPU: "Процессор",
  RAM: "ОЗУ",
  GPU: "Видеокарта",
  PSU: "Блок питания",
  STORAGE: "Накопитель"
};

const sceneRoot = document.getElementById("preview-scene");
const errorBox = document.getElementById("preview-error");
const componentsList = document.getElementById("preview-components");
const issuesBox = document.getElementById("preview-issues");
const compatibilityBox = document.getElementById("preview-compatibility");
const legendBox = document.getElementById("preview-legend");

const btnOutside = document.getElementById("cam-outside");
const btnInside = document.getElementById("cam-inside");
const btnTop = document.getElementById("cam-top");
const btnExploded = document.getElementById("toggle-exploded");
const btnAssembly = document.getElementById("toggle-assembly");
const buttons = [btnOutside, btnInside, btnTop, btnExploded, btnAssembly].filter(Boolean);

let issueFocusHandler = null;
let activeIssue = null;

bindIssueClicks();
bootstrap();

function bindIssueClicks() {
  if (!issuesBox) {
    return;
  }
  issuesBox.addEventListener("click", (event) => {
    const issueNode = event.target.closest(".issue[data-code]");
    if (!issueNode) {
      return;
    }
    if (activeIssue && activeIssue !== issueNode) {
      activeIssue.classList.remove("focused");
    }
    activeIssue = issueNode;
    activeIssue.classList.add("focused");
    if (issueFocusHandler) {
      issueFocusHandler(issueNode.dataset.code || "", issueNode.dataset.message || "");
    }
  });
}

async function bootstrap() {
  if (!sceneRoot || !window.PC_PREVIEW || !window.PC_PREVIEW.buildId) {
    showMessage("Не удалось инициализировать превью.", "error");
    return;
  }
  renderLegend();
  toggleToolbar(false);

  try {
    const buildId = Number(window.PC_PREVIEW.buildId);
    const data = await getJson(`/api/builds/${buildId}/visual`);
    renderSidebar(data);
    try {
      const T = await loadThree();
      renderScene(data, T);
      toggleToolbar(true);
    } catch (e) {
      console.warn("3D недоступно, fallback:", e);
      renderFallback(data);
      showMessage("3D-библиотека недоступна. Показан упрощенный 2D-вид.", "warning");
    }
  } catch (e) {
    showMessage(e.message || "Ошибка загрузки данных.", "error");
  }
}

function toggleToolbar(enabled) {
  buttons.forEach((b) => {
    b.disabled = !enabled;
  });
}

async function getJson(url) {
  const res = await fetch(url, { headers: { Accept: "application/json" } });
  if (!res.ok) {
    throw new Error(`Ошибка API: HTTP ${res.status}`);
  }
  const ct = res.headers.get("content-type") || "";
  if (!ct.includes("application/json")) {
    throw new Error("API вернул не JSON.");
  }
  return res.json();
}

async function loadThree() {
  let lastError;
  for (const src of SOURCES) {
    try {
      const mod = await import(src);
      if (mod && mod.Scene) {
        return mod;
      }
    } catch (e) {
      lastError = e;
    }
  }
  throw lastError || new Error("Не удалось загрузить three.js");
}

function renderLegend() {
  if (!legendBox) {
    return;
  }
  legendBox.innerHTML = "";
  ORDER.forEach((cat) => {
    const row = document.createElement("div");
    row.className = "preview-legend-item";
    const dot = document.createElement("span");
    dot.className = "preview-legend-dot";
    dot.style.backgroundColor = `#${(COLORS[cat] || 0x555555).toString(16).padStart(6, "0")}`;
    const text = document.createElement("span");
    text.textContent = LABELS[cat] || cat;
    row.append(dot, text);
    legendBox.appendChild(row);
  });
}

function renderSidebar(data) {
  if (!componentsList || !compatibilityBox || !issuesBox) {
    return;
  }
  componentsList.innerHTML = "";
  const components = Array.isArray(data.components) ? data.components : [];
  if (components.length === 0) {
    const li = document.createElement("li");
    li.className = "muted";
    li.textContent = "Компоненты еще не добавлены.";
    componentsList.appendChild(li);
  }
  components.forEach((c) => {
    const li = document.createElement("li");
    li.textContent = `${LABELS[c.category] || c.category}: ${c.vendor} ${c.model} x${c.qty}`;
    const small = document.createElement("div");
    small.className = "muted";
    small.style.fontSize = "12px";
    small.textContent = shortSpecs(c);
    if (small.textContent) {
      li.appendChild(small);
    }
    componentsList.appendChild(li);
  });

  compatibilityBox.className = data.compatible ? "message success" : "message error";
  compatibilityBox.textContent = data.compatible ? "Сборка совместима (ошибок нет)." : "Обнаружены ошибки совместимости.";

  issuesBox.innerHTML = "";
  (data.issues || []).forEach((issue) => {
    const div = document.createElement("div");
    div.className = `issue clickable ${issue.severity === "ERROR" ? "error" : "warning"}`;
    div.dataset.code = issue.code || "";
    div.dataset.message = issue.message || "";
    div.title = "Нажмите для фокуса";
    div.innerHTML = `<strong>${issue.code}</strong><div>${issue.message}</div>`;
    issuesBox.appendChild(div);
  });
  if ((data.issues || []).length === 0) {
    const muted = document.createElement("div");
    muted.className = "muted";
    muted.textContent = "Проблем совместимости не найдено.";
    issuesBox.appendChild(muted);
  }
}

function renderScene(data, T) {
  const width = Math.max(sceneRoot.clientWidth, 500);
  const height = Math.max(sceneRoot.clientHeight, 420);

  const scene = new T.Scene();
  scene.background = new T.Color(0xe8eef9);
  scene.fog = new T.Fog(0xe8eef9, 3.2, 8.6);

  const camera = new T.PerspectiveCamera(44, width / height, 0.01, 100);
  const cameraState = {
    radius: 3.45,
    theta: 0.92,
    phi: 1.17,
    target: new T.Vector3(0, 0.75, 0),
    transition: null,
    preset: "outside"
  };
  const viewState = { exploded: false, assembly: false, reveal: ORDER.length, nextRevealAt: 0, pulseEnd: {} };

  const renderer = new T.WebGLRenderer({ antialias: true, alpha: false, powerPreference: "high-performance" });
  renderer.setPixelRatio(Math.min(window.devicePixelRatio || 1, 2));
  renderer.setSize(width, height);
  renderer.outputColorSpace = T.SRGBColorSpace;
  renderer.toneMapping = T.ACESFilmicToneMapping;
  renderer.toneMappingExposure = 1.03;
  renderer.shadowMap.enabled = true;
  renderer.shadowMap.type = T.PCFSoftShadowMap;

  sceneRoot.innerHTML = "";
  sceneRoot.appendChild(renderer.domElement);

  scene.add(new T.AmbientLight(0xffffff, 0.25));
  scene.add(new T.HemisphereLight(0xd0e1ff, 0x2f3d51, 0.62));
  const key = new T.DirectionalLight(0xffffff, 1.15);
  key.position.set(3.8, 5.5, 2.5);
  key.castShadow = true;
  key.shadow.mapSize.width = 2048;
  key.shadow.mapSize.height = 2048;
  key.shadow.camera.left = -3.2;
  key.shadow.camera.right = 3.2;
  key.shadow.camera.top = 3.2;
  key.shadow.camera.bottom = -3.2;
  scene.add(key);
  const fill = new T.DirectionalLight(0xa4bcff, 0.45);
  fill.position.set(-3.6, 2.7, -2.8);
  scene.add(fill);
  const rim = new T.PointLight(0xa5b9ff, 0.55, 8);
  rim.position.set(0.2, 1.4, -2.2);
  scene.add(rim);

  const stage = new T.Mesh(
    new T.CylinderGeometry(2.6, 2.65, 0.08, 64),
    new T.MeshStandardMaterial({ color: 0xdde4f2, roughness: 0.95, metalness: 0.06 })
  );
  stage.position.y = -0.04;
  stage.receiveShadow = true;
  scene.add(stage);
  const floor = new T.Mesh(
    new T.PlaneGeometry(10, 10),
    new T.MeshStandardMaterial({ color: 0xe4e9f2, roughness: 0.96, metalness: 0.02 })
  );
  floor.rotation.x = -Math.PI / 2;
  floor.position.y = -0.05;
  floor.receiveShadow = true;
  scene.add(floor);
  const grid = new T.GridHelper(8, 20, 0xa0afc4, 0xd6ddea);
  grid.position.y = -0.045;
  scene.add(grid);

  const root = new T.Group();
  scene.add(root);
  const byCat = groupByCategory(data.components || []);
  const caseComp = first(byCat.CASE);
  const caseDims = { width: 230, height: 470, depth: Math.max(numSpec(caseComp, "max_gpu_length_mm", 330) + 130, 420) };
  const nodes = [];
  const catObjects = {};
  const catIndex = {};
  const tmpScale = new T.Vector3();

  const addNode = (cat, obj, pos) => {
    const idx = catIndex[cat] || 0;
    catIndex[cat] = idx + 1;
    obj.position.copy(pos);
    obj.userData.basePos = pos.clone();
    obj.userData.explPos = explodedPosition(T, cat, pos, idx);
    obj.userData.rank = RANK[cat] ?? ORDER.length;
    markMesh(obj);
    root.add(obj);
    nodes.push(obj);
    if (!catObjects[cat]) {
      catObjects[cat] = [];
    }
    catObjects[cat].push(obj);
  };
  const box = (x, y, z, color, opt = {}) => {
    const m = new T.Mesh(
      new T.BoxGeometry(mm(x), mm(y), mm(z)),
      new T.MeshStandardMaterial({
        color,
        roughness: opt.roughness ?? 0.48,
        metalness: opt.metalness ?? 0.22,
        transparent: opt.opacity != null && opt.opacity < 1,
        opacity: opt.opacity ?? 1,
        emissive: new T.Color(0x0b0f15),
        emissiveIntensity: 0.08
      })
    );
    m.position.set(opt.x || 0, opt.y || 0, opt.z || 0);
    return m;
  };

  const caseGroup = new T.Group();
  caseGroup.add(box(caseDims.width, caseDims.height, caseDims.depth, COLORS.CASE, { roughness: 0.2, metalness: 0.55, opacity: 0.14 }));
  caseGroup.add(new T.LineSegments(
    new T.EdgesGeometry(new T.BoxGeometry(mm(caseDims.width), mm(caseDims.height), mm(caseDims.depth))),
    new T.LineBasicMaterial({ color: 0x6a7789, transparent: true, opacity: 0.55 })
  ));
  addNode("CASE", caseGroup, new T.Vector3(0, mm(caseDims.height) / 2, 0));

  const mb = first(byCat.MOTHERBOARD);
  if (mb) {
    const d = motherboardDims(spec(mb, "form_factor", "ATX").toUpperCase());
    const g = new T.Group();
    g.add(box(8, d.height, d.width, COLORS.MOTHERBOARD, { roughness: 0.62, metalness: 0.12 }));
    g.add(box(26, 28, 42, 0x38495f, { x: 0.016, y: 0.07, z: 0.07 }));
    addNode("MOTHERBOARD", g, new T.Vector3(-mm(caseDims.width) * 0.24, mm(caseDims.height) * 0.55, 0));
  }
  const cpu = first(byCat.CPU);
  if (cpu) {
    const g = new T.Group();
    g.add(box(50, 8, 50, COLORS.CPU, { roughness: 0.45, metalness: 0.4 }));
    g.add(box(38, 14, 38, 0xb7bec7, { y: 0.012, roughness: 0.2, metalness: 0.7 }));
    addNode("CPU", g, new T.Vector3(-mm(caseDims.width) * 0.2, mm(caseDims.height) * 0.61, -0.08));
  }

  let ramZ = -0.13;
  (byCat.RAM || []).forEach((ram) => {
    const sticks = Math.max(numSpec(ram, "sticks", 2), 1) * Math.max(ram.qty || 1, 1);
    for (let i = 0; i < sticks; i += 1) {
      const g = new T.Group();
      g.add(box(8, 36, 140, COLORS.RAM, { roughness: 0.42, metalness: 0.28 }));
      g.add(box(10, 5, 125, 0xd6d4f4, { y: 0.013, roughness: 0.2, metalness: 0.55 }));
      addNode("RAM", g, new T.Vector3(-mm(caseDims.width) * 0.16, mm(caseDims.height) * 0.6, ramZ));
      ramZ += 0.043;
    }
  });

  const gpu = first(byCat.GPU);
  if (gpu) {
    const len = numSpec(gpu, "length_mm", 260);
    const g = new T.Group();
    g.add(box(52, 120, len, COLORS.GPU, { roughness: 0.32, metalness: 0.24 }));
    g.add(box(56, 16, len - 8, 0x284b64, { x: 0.018, y: 0.016, roughness: 0.3 }));
    const fanGeom = new T.CylinderGeometry(mm(17), mm(17), mm(8), 24);
    const fanMat = new T.MeshStandardMaterial({ color: 0x0d1621, roughness: 0.3, metalness: 0.7 });
    const f1 = new T.Mesh(fanGeom, fanMat);
    const f2 = new T.Mesh(fanGeom, fanMat);
    f1.rotation.z = Math.PI / 2;
    f2.rotation.z = Math.PI / 2;
    f1.position.set(mm(14), mm(1), -mm(len * 0.18));
    f2.position.set(mm(14), mm(1), mm(len * 0.18));
    g.add(f1, f2);
    addNode("GPU", g, new T.Vector3(-0.02, mm(caseDims.height) * 0.47, 0.02));
  }

  const psu = first(byCat.PSU);
  if (psu) {
    const g = new T.Group();
    g.add(box(150, 86, 140, COLORS.PSU, { roughness: 0.35, metalness: 0.5 }));
    g.add(box(148, 3, 138, 0x1c2330, { y: 0.042, roughness: 0.28 }));
    addNode("PSU", g, new T.Vector3(mm(caseDims.width) * 0.2, mm(86) / 2 + 0.02, mm(caseDims.depth) * 0.24));
  }

  let stZ = -0.26;
  (byCat.STORAGE || []).forEach((st) => {
    const qty = Math.max(st.qty || 1, 1);
    for (let i = 0; i < qty; i += 1) {
      const type = spec(st, "type", "SATA").toUpperCase();
      const ssd = spec(st, "is_ssd", "true") === "true";
      const d = type === "M2" ? { w: 22, h: 3, z: 80 } : (ssd ? { w: 70, h: 7, z: 100 } : { w: 101, h: 26, z: 147 });
      const g = new T.Group();
      g.add(box(d.w, d.h, d.z, type === "M2" ? 0x8c7f56 : COLORS.STORAGE, { roughness: 0.5, metalness: 0.2 }));
      g.add(box(d.w * 0.8, Math.max(d.h * 0.35, 1.5), d.z * 0.25, 0xefe8d4, { y: mm(d.h) * 0.22, z: -mm(d.z) * 0.2 }));
      if (type === "M2") {
        addNode("STORAGE", g, new T.Vector3(-mm(caseDims.width) * 0.19, mm(caseDims.height) * 0.53, 0.18 + i * 0.05));
      } else {
        addNode("STORAGE", g, new T.Vector3(mm(caseDims.width) * 0.18, mm(d.h) / 2 + 0.14, stZ));
        stZ += 0.064;
      }
    }
  });

  paintIssueSeverities(data.issues || [], catObjects, T);

  const preset = (name, target) => {
    const c = target ? target.clone() : new T.Vector3(0, 0.75, 0);
    if (name === "inside") return { radius: 1.55, theta: 1.2, phi: 1.34, target: c };
    if (name === "top") return { radius: 2.85, theta: 1.57, phi: 0.34, target: c };
    return { radius: 3.45, theta: 0.92, phi: 1.17, target: c };
  };
  const setCamTransition = (to, duration = 650) => {
    cameraState.transition = {
      from: { radius: cameraState.radius, theta: cameraState.theta, phi: cameraState.phi, target: cameraState.target.clone() },
      to: { radius: to.radius, theta: to.theta, phi: to.phi, target: to.target.clone() },
      start: performance.now(),
      duration
    };
  };
  const applyCam = () => {
    const p = clamp(cameraState.phi, 0.18, Math.PI - 0.18);
    const s = Math.sin(p);
    camera.position.set(
      cameraState.target.x + cameraState.radius * s * Math.sin(cameraState.theta),
      cameraState.target.y + cameraState.radius * Math.cos(p),
      cameraState.target.z + cameraState.radius * s * Math.cos(cameraState.theta)
    );
    camera.lookAt(cameraState.target);
  };
  const setActiveButtons = () => {
    setButtonActive(btnOutside, cameraState.preset === "outside");
    setButtonActive(btnInside, cameraState.preset === "inside");
    setButtonActive(btnTop, cameraState.preset === "top");
    setButtonActive(btnExploded, viewState.exploded);
    setButtonActive(btnAssembly, viewState.assembly);
    if (btnExploded) btnExploded.textContent = `Exploded view: ${viewState.exploded ? "вкл" : "выкл"}`;
    if (btnAssembly) btnAssembly.textContent = `Анимация сборки: ${viewState.assembly ? "вкл" : "выкл"}`;
  };
  const focusCats = (cats) => {
    const center = categoryCenter(T, cats, catObjects);
    const inside = cats.some((c) => c === "CPU" || c === "MOTHERBOARD" || c === "RAM");
    const gpuCase = cats.includes("GPU");
    setCamTransition(inside ? { radius: 1.85, theta: 1.08, phi: 1.3, target: center } : (gpuCase ? { radius: 2.15, theta: 0.85, phi: 1.16, target: center } : { radius: 2.25, theta: 1.05, phi: 1.2, target: center }), 700);
    const end = performance.now() + 1600;
    cats.forEach((c) => {
      viewState.pulseEnd[c] = end;
    });
    cameraState.preset = "";
    setActiveButtons();
  };
  issueFocusHandler = (code, message) => {
    const cats = issueCategories(code, message);
    if (cats.length) {
      focusCats(cats);
    }
  };

  if (btnOutside) btnOutside.onclick = () => { cameraState.preset = "outside"; setCamTransition(preset("outside")); setActiveButtons(); };
  if (btnInside) btnInside.onclick = () => { cameraState.preset = "inside"; setCamTransition(preset("inside")); setActiveButtons(); };
  if (btnTop) btnTop.onclick = () => { cameraState.preset = "top"; setCamTransition(preset("top")); setActiveButtons(); };
  if (btnExploded) btnExploded.onclick = () => { viewState.exploded = !viewState.exploded; setActiveButtons(); };
  if (btnAssembly) btnAssembly.onclick = () => {
    viewState.assembly = !viewState.assembly;
    viewState.reveal = viewState.assembly ? 0 : ORDER.length;
    viewState.nextRevealAt = 0;
    setActiveButtons();
  };
  setActiveButtons();

  setupControls(renderer.domElement, cameraState, () => {
    cameraState.transition = null;
    cameraState.preset = "";
    setActiveButtons();
  });

  window.addEventListener("resize", () => {
    const w = Math.max(sceneRoot.clientWidth, 500);
    const h = Math.max(sceneRoot.clientHeight, 420);
    camera.aspect = w / h;
    camera.updateProjectionMatrix();
    renderer.setSize(w, h);
  });

  const loop = (now = 0) => {
    if (cameraState.transition) {
      const tr = cameraState.transition;
      const t = clamp((now - tr.start) / tr.duration, 0, 1);
      const e = easeInOutCubic(t);
      cameraState.radius = lerp(tr.from.radius, tr.to.radius, e);
      cameraState.theta = lerpAngle(tr.from.theta, tr.to.theta, e);
      cameraState.phi = lerp(tr.from.phi, tr.to.phi, e);
      cameraState.target.copy(tr.from.target.clone().lerp(tr.to.target, e));
      if (t >= 1) cameraState.transition = null;
    }
    if (viewState.assembly) {
      if (!viewState.nextRevealAt) viewState.nextRevealAt = now + 250;
      if (viewState.reveal < ORDER.length && now >= viewState.nextRevealAt) {
        viewState.reveal += 1;
        viewState.nextRevealAt = now + 520;
      }
    }
    nodes.forEach((node) => {
      const toPos = viewState.exploded ? node.userData.explPos : node.userData.basePos;
      node.position.lerp(toPos, 0.14);
      const visible = !viewState.assembly || node.userData.rank < viewState.reveal;
      const s = visible ? 1 : 0.001;
      tmpScale.set(s, s, s);
      node.scale.lerp(tmpScale, 0.2);
    });
    Object.entries(catObjects).forEach(([cat, objects]) => {
      const end = viewState.pulseEnd[cat] || 0;
      const active = now < end;
      const pulse = active ? 0.18 + 0.16 * (0.5 + Math.sin(now * 0.02) * 0.5) : 0.08;
      const em = active ? 0x2d66cc : 0x0b0f15;
      objects.forEach((obj) => applyMaterial(obj, (m) => {
        if (m.emissive) m.emissive.setHex(em);
        m.emissiveIntensity = pulse;
      }));
    });
    applyCam();
    renderer.render(scene, camera);
    requestAnimationFrame(loop);
  };
  loop();
}

function markMesh(object) {
  object.traverse((n) => {
    if (!n.isMesh) return;
    n.castShadow = true;
    n.receiveShadow = true;
    const mats = Array.isArray(n.material) ? n.material : [n.material];
    mats.forEach((m) => {
      if (!m) return;
      if (m.color) m.userData.baseColor = m.color.getHex();
      if (m.emissive) m.emissive.setHex(0x0b0f15);
      m.emissiveIntensity = 0.08;
    });
  });
}

function applyMaterial(object, fn) {
  object.traverse((n) => {
    if (!n.isMesh) return;
    const mats = Array.isArray(n.material) ? n.material : [n.material];
    mats.forEach((m) => {
      if (m) fn(m);
    });
  });
}

function paintIssueSeverities(issues, catObjects, T) {
  const sev = {};
  issues.forEach((i) => {
    issueCategories(i.code, i.message).forEach((c) => {
      if (!sev[c] || sev[c] === "WARNING") sev[c] = i.severity;
    });
  });
  Object.entries(sev).forEach(([cat, s]) => {
    (catObjects[cat] || []).forEach((obj) => {
      applyMaterial(obj, (m) => {
        if (!m.color) return;
        m.color.setHex(s === "ERROR" ? 0xc43838 : 0xcf9829);
        m.userData.baseColor = m.color.getHex();
        if (m.emissive) m.emissive = new T.Color(0x0b0f15);
      });
    });
  });
}

function setupControls(canvas, cameraState, changed) {
  let drag = false;
  let px = 0;
  let py = 0;
  canvas.style.touchAction = "none";
  canvas.addEventListener("pointerdown", (e) => {
    drag = true;
    px = e.clientX;
    py = e.clientY;
    canvas.setPointerCapture(e.pointerId);
  });
  canvas.addEventListener("pointermove", (e) => {
    if (!drag) return;
    cameraState.theta -= (e.clientX - px) * 0.008;
    cameraState.phi = clamp(cameraState.phi + (e.clientY - py) * 0.008, 0.18, Math.PI - 0.18);
    px = e.clientX;
    py = e.clientY;
    changed();
  });
  canvas.addEventListener("pointerup", (e) => {
    drag = false;
    canvas.releasePointerCapture(e.pointerId);
  });
  canvas.addEventListener("pointercancel", () => {
    drag = false;
  });
  canvas.addEventListener("wheel", (e) => {
    e.preventDefault();
    cameraState.radius = clamp(cameraState.radius + e.deltaY * 0.002, 1.4, 8.8);
    changed();
  }, { passive: false });
}

function renderFallback(data) {
  sceneRoot.innerHTML = "";
  const wrap = document.createElement("div");
  wrap.className = "preview-fallback";
  let count = 0;
  const grouped = groupByCategory(data.components || []);
  ORDER.forEach((cat) => {
    (grouped[cat] || []).forEach((item) => {
      const card = document.createElement("div");
      card.className = "preview-fallback-item";
      card.style.borderLeftColor = `#${(COLORS[cat] || 0x555555).toString(16).padStart(6, "0")}`;
      card.innerHTML = `<strong>${LABELS[cat] || cat}</strong><div>${item.vendor} ${item.model}</div><small>x${item.qty}</small>`;
      wrap.appendChild(card);
      count += 1;
    });
  });
  if (!count) wrap.innerHTML = "<p class='muted'>Сборка пустая, визуализировать нечего.</p>";
  sceneRoot.appendChild(wrap);
}

function issueCategories(code, message) {
  switch (code) {
    case "CPU_SOCKET_MISMATCH": return ["CPU", "MOTHERBOARD"];
    case "RAM_TYPE_MISMATCH":
    case "RAM_SPEED_DOWNCLOCK": return ["RAM", "MOTHERBOARD"];
    case "GPU_TOO_LONG": return ["GPU", "CASE"];
    case "MB_CASE_FORM_FACTOR": return ["MOTHERBOARD", "CASE"];
    case "PSU_INSUFFICIENT_HEADROOM": return ["PSU"];
    case "STORAGE_PORTS_LIMIT": return ["STORAGE", "MOTHERBOARD"];
    default: break;
  }
  const text = (message || "").toLowerCase();
  if (code && code.startsWith("RULE_")) {
    if (text.includes("psu") || text.includes("бп") || text.includes("watt")) return ["PSU"];
    if (text.includes("ddr5") || text.includes("ram")) return ["RAM", "MOTHERBOARD"];
    if (text.includes("m.2") || text.includes("ssd") || text.includes("накоп")) return ["STORAGE", "MOTHERBOARD"];
    if (text.includes("socket")) return ["CPU", "MOTHERBOARD"];
    return ["CPU", "MOTHERBOARD", "GPU", "PSU"];
  }
  return [];
}

function categoryCenter(T, cats, catObjects) {
  const pts = [];
  cats.forEach((c) => {
    (catObjects[c] || []).forEach((obj) => {
      const p = new T.Vector3();
      obj.getWorldPosition(p);
      pts.push(p);
    });
  });
  if (!pts.length) return new T.Vector3(0, 0.75, 0);
  const res = new T.Vector3();
  pts.forEach((p) => res.add(p));
  return res.divideScalar(pts.length);
}

function explodedPosition(T, cat, base, idx) {
  const step = 0.07 * idx;
  let off = new T.Vector3(0, 0, 0);
  if (cat === "MOTHERBOARD") off = new T.Vector3(-0.44, 0.2, 0);
  if (cat === "CPU") off = new T.Vector3(-0.28, 0.34, -0.16);
  if (cat === "RAM") off = new T.Vector3(-0.36, 0.3, -0.22 + step);
  if (cat === "GPU") off = new T.Vector3(0.42, 0.12, 0.05 + step * 0.2);
  if (cat === "PSU") off = new T.Vector3(0.46, -0.12, 0.36);
  if (cat === "STORAGE") off = new T.Vector3(0.5, 0.08, -0.26 + step);
  return base.clone().add(off);
}

function groupByCategory(components) {
  return (Array.isArray(components) ? components : []).reduce((acc, c) => {
    if (!acc[c.category]) acc[c.category] = [];
    acc[c.category].push(c);
    return acc;
  }, {});
}

function shortSpecs(component) {
  if (!component || !component.specs) return "";
  if (component.category === "CPU") return [spec(component, "socket", ""), spec(component, "tdp", "") && `TDP ${spec(component, "tdp", "")}W`].filter(Boolean).join(", ");
  if (component.category === "GPU") return [spec(component, "length_mm", "") && `${spec(component, "length_mm", "")} мм`, spec(component, "tdp", "") && `TDP ${spec(component, "tdp", "")}W`].filter(Boolean).join(", ");
  if (component.category === "RAM") return [spec(component, "size_gb", "") && `${spec(component, "size_gb", "")} ГБ`, spec(component, "speed_mhz", "") && `${spec(component, "speed_mhz", "")} МГц`].filter(Boolean).join(", ");
  if (component.category === "PSU") return spec(component, "watt", "") ? `${spec(component, "watt", "")}W` : "";
  return "";
}

function setButtonActive(button, active) {
  if (button) button.classList.toggle("active", !!active);
}
function first(items) { return Array.isArray(items) && items.length ? items[0] : null; }
function spec(component, key, fallback) { return component && component.specs && component.specs[key] != null ? String(component.specs[key]) : fallback; }
function numSpec(component, key, fallback) { const v = Number(spec(component, key, fallback)); return Number.isFinite(v) ? v : fallback; }
function motherboardDims(formFactor) { if (formFactor === "ITX") return { width: 170, height: 170 }; if (formFactor === "MATX") return { width: 244, height: 244 }; return { width: 244, height: 305 }; }
function mm(v) { return v * SCALE; }
function lerp(a, b, t) { return a + (b - a) * t; }
function lerpAngle(a, b, t) { const d = Math.atan2(Math.sin(b - a), Math.cos(b - a)); return a + d * t; }
function easeInOutCubic(x) { return x < 0.5 ? 4 * x * x * x : 1 - Math.pow(-2 * x + 2, 3) / 2; }
function clamp(v, min, max) { return Math.min(max, Math.max(min, v)); }
function showMessage(message, type) {
  if (!errorBox) return;
  errorBox.style.display = "block";
  errorBox.className = `message ${type === "warning" ? "warning" : "error"}`;
  errorBox.textContent = message;
}
