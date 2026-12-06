(() => {
  "use strict";
  const $ = (id) => document.getElementById(id);
  const state = { stream: null, recorder: null, chunks: [], recordings: [], startedAt: 0, timer: null, micStream: null };
  const toast = (message) => {
    const el = $("toast"); el.textContent = message; el.classList.add("show");
    clearTimeout(toast.timer); toast.timer = setTimeout(() => el.classList.remove("show"), 3300);
  };
  const supported = !!(navigator.mediaDevices && navigator.mediaDevices.getDisplayMedia && window.MediaRecorder);
  const isSecure = window.isSecureContext || location.hostname === "localhost";
  const setView = (name) => {
    document.querySelectorAll(".view").forEach(v => v.classList.toggle("active", v.id === `view-${name}`));
    document.querySelectorAll(".nav-item").forEach(b => b.classList.toggle("active", b.dataset.view === name));
    const titles = {dashboard:"Dashboard",studio:"Capture Studio",recordings:"Recordings",destinations:"Destinations",settings:"Settings"};
    $("pageTitle").textContent = titles[name] || "Dashboard";
    $("sidebar").classList.remove("open");
    if (name === "recordings") renderRecordings();
  };
  document.querySelectorAll("[data-view]").forEach(b => b.addEventListener("click", () => setView(b.dataset.view)));
  document.querySelectorAll("[data-go]").forEach(b => b.addEventListener("click", () => setView(b.dataset.go)));
  $("menuToggle").addEventListener("click", () => $("sidebar").classList.toggle("open"));
  $("todayLabel").textContent = new Intl.DateTimeFormat(undefined,{weekday:"short",month:"short",day:"numeric",year:"numeric"}).format(new Date());

  function updateStats() {
    $("captureStat").textContent = state.stream ? "Screen connected" : "Not capturing";
    $("micStat").textContent = state.micStream ? "Connected" : "Not connected";
    $("recordingCount").textContent = String(state.recordings.length);
    $("readyCount").textContent = `${state.stream ? 1 : 0}/4`;
  }
  function formatTime(ms) {
    const s = Math.floor(ms/1000), h = String(Math.floor(s/3600)).padStart(2,"0"), m = String(Math.floor(s%3600/60)).padStart(2,"0"), sec = String(s%60).padStart(2,"0");
    return `${h}:${m}:${sec}`;
  }
  function selectedMime() {
    const choices = ["video/webm;codecs=vp9,opus","video/webm;codecs=vp8,opus","video/webm"];
    return choices.find(type => MediaRecorder.isTypeSupported && MediaRecorder.isTypeSupported(type)) || "";
  }
  async function startCapture() {
    if (!supported) { toast("This browser does not support browser screen capture. Try a current desktop browser over HTTPS."); return; }
    if (!isSecure) { toast("Screen capture requires a secure HTTPS connection."); return; }
    try {
      const includeAudio = $("systemAudioToggle").checked;
      state.stream = await navigator.mediaDevices.getDisplayMedia({video:{width:{ideal:1920},height:{ideal:1080},frameRate:{ideal:30,max:60}},audio:includeAudio});
      $("preview").srcObject = state.stream; $("preview").style.display = "block"; $("previewPlaceholder").style.display = "none";
      $("previewState").textContent = "SOURCE CONNECTED";
      const track = state.stream.getVideoTracks()[0];
      const settings = track && track.getSettings ? track.getSettings() : {};
      $("captureResolution").textContent = settings.width && settings.height ? `${settings.width} × ${settings.height}${settings.width >= 1920 && settings.height >= 1080 ? " · 1080p source" : " · source-limited"}` : "Screen source connected · 1080p requested";
      $("startCapture").disabled = true; $("startRecord").disabled = false; $("stopAll").disabled = false;
      track.addEventListener("ended", stopSession);
      updateStats(); toast("Screen source connected. Start recording when ready.");
    } catch (err) {
      if (err.name !== "NotAllowedError") toast(`Could not start capture: ${err.message || "Unknown error"}`);
    }
  }
  async function startRecording() {
    if (!state.stream) { toast("Start screen capture first."); return; }
    try {
      let tracks = [...state.stream.getTracks()];
      if ($("micToggle").checked) {
        state.micStream = await navigator.mediaDevices.getUserMedia({audio:true});
        tracks = tracks.concat(state.micStream.getAudioTracks());
      }
      const combined = new MediaStream(tracks);
      const mimeType = selectedMime();
      const quality = $("qualitySelect").value;
      const bits = quality === "high" ? 8000000 : quality === "data" ? 1800000 : 6000000;
      state.chunks = [];
      state.recorder = new MediaRecorder(combined, { ...(mimeType ? {mimeType} : {}), videoBitsPerSecond:bits });
      state.recorder.ondataavailable = e => { if (e.data && e.data.size) state.chunks.push(e.data); };
      state.recorder.onerror = e => toast(`Recording error: ${e.error?.message || "Unknown error"}`);
      state.recorder.onstop = saveRecording;
      state.recorder.start(1000); state.startedAt = Date.now();
      $("startRecord").disabled = true; $("startRecord").textContent = "● Recording…";
      state.timer = setInterval(() => $("captureTimer").textContent = formatTime(Date.now()-state.startedAt), 500);
      updateStats(); toast("Recording started. Keep this page open while recording.");
    } catch (err) { toast(`Could not start recording: ${err.message || "Check microphone permission."}`); }
  }
  function saveRecording() {
    clearInterval(state.timer);
    if (!state.chunks.length) { toast("No video data was captured."); return; }
    const blob = new Blob(state.chunks, {type:state.recorder?.mimeType || "video/webm"});
    if (!blob.size) { toast("The recording was empty."); return; }
    const url = URL.createObjectURL(blob);
    state.recordings.unshift({id:Date.now(),blob,url,size:blob.size,duration:Date.now()-state.startedAt,date:new Date()});
    $("startRecord").disabled = false; $("startRecord").textContent = "● Start recording";
    updateStats(); renderRecordings(); toast("Recording saved in this page. Download it to keep a copy.");
  }
  function stopSession() {
    if (state.recorder && state.recorder.state !== "inactive") state.recorder.stop();
    if (state.stream) state.stream.getTracks().forEach(t => t.stop());
    if (state.micStream) state.micStream.getTracks().forEach(t => t.stop());
    state.stream = null; state.micStream = null;
    $("preview").srcObject = null; $("preview").style.display = "none"; $("previewPlaceholder").style.display = "block";
    $("previewState").textContent = "NO SOURCE"; $("captureResolution").textContent = "No source selected";
    $("startCapture").disabled = false; $("startRecord").disabled = true; $("stopAll").disabled = true;
    $("startRecord").textContent = "● Start recording"; clearInterval(state.timer); updateStats();
  }
  function renderRecordings() {
    const list = $("recordingList"), empty = $("emptyRecordings");
    list.innerHTML = ""; empty.style.display = state.recordings.length ? "none" : "block";
    state.recordings.forEach((r,index) => {
      const row = document.createElement("div"); row.className = "recording-item";
      const thumb = document.createElement("div"); thumb.className = "recording-thumb"; thumb.textContent = "▶";
      const info = document.createElement("div"); info.className = "recording-info";
      const title = document.createElement("b"); title.textContent = `Gameplay recording ${state.recordings.length-index}`;
      const meta = document.createElement("small"); meta.textContent = `${r.date.toLocaleString()} · ${formatTime(r.duration)} · ${(r.size/1024/1024).toFixed(1)} MB · WebM`;
      info.append(title,meta);
      const actions = document.createElement("div"); actions.className = "recording-actions";
      const download = document.createElement("button"); download.textContent = "Download"; download.addEventListener("click", () => { const a=document.createElement("a");a.href=r.url;a.download=`gaming-live-studio-${r.id}.webm`;a.click(); });
      const remove = document.createElement("button"); remove.textContent = "Delete"; remove.addEventListener("click", () => { URL.revokeObjectURL(r.url);state.recordings.splice(index,1);updateStats();renderRecordings(); });
      actions.append(download,remove);row.append(thumb,info,actions);list.append(row);
    });
  }
  $("startCapture").addEventListener("click", startCapture);
  $("startRecord").addEventListener("click", startRecording);
  $("stopAll").addEventListener("click", stopSession);
  $("clearRecordings").addEventListener("click", () => { if (!state.recordings.length) return; if (!confirm("Delete all recordings from this page's list? Downloaded files will not be affected.")) return; state.recordings.forEach(r=>URL.revokeObjectURL(r.url));state.recordings=[];updateStats();renderRecordings(); });
  $("themeSelect").addEventListener("change", e => { document.body.classList.toggle("light-theme",e.target.value==="light"); try{localStorage.setItem("gls-theme",e.target.value)}catch(_){} });
  $("defaultQuality").addEventListener("change", e => { $("qualitySelect").value=e.target.value;try{localStorage.setItem("gls-quality",e.target.value)}catch(_){} });
  try { const theme=localStorage.getItem("gls-theme"); if(theme==="light"){$("themeSelect").value="light";document.body.classList.add("light-theme");} const q=localStorage.getItem("gls-quality");if(q){$("defaultQuality").value=q;$("qualitySelect").value=q;} } catch(_){}
  if (!supported || !isSecure) { $("supportBadge").textContent="Limited";$("supportText").textContent=!isSecure?"HTTPS is required for screen capture.":"This browser lacks the required screen-capture or recording APIs."; }
  else { $("supportBadge").textContent="Available";$("supportText").textContent="Browser screen capture and MediaRecorder APIs detected. Device/browser restrictions still apply."; }
  updateStats();
  window.addEventListener("beforeunload", e => { if(state.recorder && state.recorder.state==="recording"){e.preventDefault();e.returnValue="A recording is in progress."; } });
})();