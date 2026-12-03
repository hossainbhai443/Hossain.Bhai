‎<html lang="bn">
‎<head>
‎<meta charset=<!DOCTYPE"UTF-8">
‎<meta name="viewport" content="width=device-width, initial-scale=1">
‎<title>Hossain Bhai Admin Panel</title>
‎<script src="https://cdn.jsdelivr.net/npm/@supabase/supabase-js@2"></script>
‎
‎<style>
‎*{box-sizing:border-box}
‎body{margin:0;background:#0b1220;color:white;font-family:Arial}
‎header{background:#14213d;padding:18px;text-align:center}
‎main{max-width:900px;margin:auto;padding:15px}
‎.card{background:#17243a;padding:18px;border-radius:12px;margin:15px 0}
‎input{width:100%;padding:13px;margin:8px 0;background:#263650;color:white;border:1px solid #456;border-radius:7px}
‎button{background:#2563eb;color:white;padding:12px;border:0;border-radius:7px;margin:5px 0;cursor:pointer}
‎.full{width:100%}
‎.danger{background:#dc2626}
‎.hidden{display:none!important}
‎h2{color:#60a5fa}
‎small{color:#aabbd2}
‎table{width:100%;border-collapse:collapse}
‎td,th{padding:9px;border-bottom:1px solid #456;text-align:left}
‎.scroll{overflow:auto}
‎</style>
‎</head>
‎
‎<body>
‎<header>
‎<h1>HOSSAIN BHAI</h1>
‎<p>Admin Control Panel</p>
‎</header>
‎
‎<main>
‎
‎<div class="card" id="connection">
‎<h2>Database Connection</h2>
‎<input id="url" placeholder="Supabase Project URL">
‎<input id="key" placeholder="Supabase Publishable / Anon Key">
‎<button class="full" onclick="connect()">Connect Database</button>
‎</div>
‎
‎<div class="card hidden" id="auth">
‎<h2>Login / Registration</h2>
‎<input id="email" type="email" placeholder="Email">
‎<input id="password" type="password" placeholder="Password">
‎<button class="full" onclick="login()">Admin / User Login</button>
‎<button class="full" onclick="register()">Create Account</button>
‎</div>
‎
‎<div id="dashboard" class="hidden">
‎
‎<div class="card">
‎<h2>Dashboard</h2>
‎<p>Account: <span id="account"></span></p>
‎<p>Role: <span id="role"></span></p>
‎<p>Total Users: <span id="users">—</span></p>
‎<p>Total Files: <span id="files">0</span></p>
‎<p>Storage Target: 100 GB</p>
‎<button class="danger full" onclick="logout()">Logout</button>
‎</div>
‎
‎<div class="card">
‎<h2>File Upload</h2>
‎<input type="file" id="uploadfile">
‎<button class="full" onclick="upload()">Upload File</button>
‎</div>
‎
‎<div class="card">
‎<h2>My Files</h2>
‎<div class="scroll">
‎<table>
‎<thead><tr><th>File</th><th>Size</th><th>Action</th></tr></thead>
‎<tbody id="filelist"></tbody>
‎</table>
‎</div>
‎</div>
‎
‎<div class="card hidden" id="adminarea">
‎<h2>Admin User Management</h2>
‎<div class="scroll">
‎<table>
‎<thead><tr><th>Email</th><th>Role</th><th>Status</th><th>Action</th></tr></thead>
‎<tbody id="userlist"></tbody>
‎</table>
‎</div>
‎</div>
‎
‎</div>
‎
‎<p id="msg"></p>
‎</main>
‎
‎<script>
‎let db=null;
‎let current=null;
‎let profile=null;
‎
‎function message(t){
‎ document.getElementById("msg").textContent=t;
‎}
‎
‎async function connect(){
‎ const url=document.getElementById("url").value.trim();
‎ const key=document.getElementById("key").value.trim();
‎ if(!url||!key)return message("URL এবং Key দিন");
‎
‎ try{
‎ db=window.supabase.createClient(url,key);
‎ const {data:{session}}=await db.auth.getSession();
‎ document.getElementById("connection").classList.add("hidden");
‎ document.getElementById("auth").classList.remove("hidden");
‎
‎ if(session) await start(session);
‎
‎ db.auth.onAuthStateChange((event,session)=>{
‎   if(session)setTimeout(()=>start(session),0);
‎   else showAuth();
‎ }catch(e){message(e.message)}
‎}
‎
‎async function register(){
‎ const email=document.getElementById("email").value.trim();
‎ const password=document.getElementById("password").value;
‎ const {error}=await db.auth.signUp({email,password});
‎ message(error?error.message:"Registration submitted. Email verification check করুন।");
‎}
‎
‎async function login(){
‎ const email=document.getElementById("email").value.trim();
‎ const password=document.getElementById("password").value;
‎ const {error}=await db.auth.signInWithPassword({email,password});
‎ if(error)message(error.message);
‎}
‎
‎async function start(session){
‎ current=session;
‎ const {data,error}=await db.from("profiles")
‎ .select("id,email,role,blocked")
‎ .eq("id",session.user.id).single();
‎
‎ if(error){message(error.message);return}
‎ profile=data;
‎
‎ if(profile.blocked){
‎  await db.auth.signOut();
‎  message("আপনার Account Block করা হয়েছে");
‎  return;
‎ }
‎
‎ document.getElementById("auth").classList.add("hidden");
‎ document.getElementById("dashboard").classList.remove("hidden");
‎ document.getElementById("account").textContent=profile.email;
‎ document.getElementById("role").textContent=profile.role;
‎
‎ const admin=profile.role==="admin";
‎ document.getElementById("adminarea").classList.toggle("hidden",!admin);
‎
‎ await loadFiles();
‎ if(admin)await loadUsers();
‎}
‎
‎function showAuth(){
‎ document.getElementById("dashboard").classList.add("hidden");
‎ document.getElementById("auth").classList.remove("hidden");
‎}
‎
‎async function upload(){
‎ const f=do