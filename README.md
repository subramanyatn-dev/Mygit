# Mygit 🐙 — A Mini Git-like Version Control in Java

Ever wondered how Git works under the hood?  
This project is a **minimal version control system** built in **Java**, using [Picocli](https://picocli.info/) for the CLI.  
![output](ss1.png)
It supports the following commands:

- `init` → Initialize a repo
- `add` → Stage files
- `commit` → Create snapshots
- `log` → View commit history
- `revert` → Restore working directory to any commit

---

## 📂 Repo Structure

When you run `mygit init`, it creates a hidden folder `.mygit`:

.mygit/
├── commits/ # JSON snapshots of commits
├── objects/ # File blobs (content hashed by SHA-1)
└── index.json # Staging area


Each commit JSON looks like this:

```json
{
  "id": "1",
  "message": "first snapshot",
  "timestamp": "Mon Sep 01 18:04:55 IST 2025",
  "files": {
    "fol1/index.html": "3d31058e...",
    "fol2/hello.java": "7f6a79e6..."
  }
}
```
🚀 Usage

Run commands via Maven:

# Initialize repo
mvn -q -DskipTests exec:java -Dexec.args="init"

# Stage files
mvn -q -DskipTests exec:java -Dexec.args="add fol1/index.html"
mvn -q -DskipTests exec:java -Dexec.args="add fol2/hello.java"

# Commit snapshot
mvn -q -DskipTests exec:java -Dexec.args='commit -m "first snapshot"'

# View history
mvn -q -DskipTests exec:java -Dexec.args="log"

# Revert back
mvn -q -DskipTests exec:java -Dexec.args="revert 1"

🖥 Example Session
Initial Commit & Log

Revert to Old Snapshot

🛠 Tech Stack

    Java 21

    Maven

    Picocli

→ for CLI parsing

Jackson

    → for JSON serialization

📌 Next Steps

    status → show staged/unstaged/untracked files

    Branch support

    Packaging as a standalone CLI tool (brew install mygit 😎)

💡 Why?

This project is for learning purposes — a simple way to understand how Git manages objects, commits, and history.
It is not meant as a production replacement for Git, but as a tool to explore version control concepts.


---

⚡ Next Action for you:  

1. Create a folder inside your project:
   ```zsh
   mkdir docs

    Save your screenshots as:

        docs/ss1.png → showing commit + log

        docs/ss2.png → showing revert

    Commit everything:

git add README.md docs/ss1.png docs/ss2.png
git commit -m "Added README and screenshots"
git push origin main


