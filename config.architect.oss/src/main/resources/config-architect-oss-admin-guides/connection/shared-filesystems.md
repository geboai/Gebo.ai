# Gebo.ai: shared filesystems connection guide

Index the folders and files the Gebo.ai server reaches (file server, network share, local folder) in Gebo.ai knowledge bases

The guide writes http://localhost:12999 as the address of Gebo.ai, the one of a local installation: use the address of this installation in its place.

## How to use this guide

The guide has four parts, to be followed in order:

| Part | Where | Who | Result |
| --- | --- | --- | --- |
| **A** | the server Gebo.ai runs on | who manages that server | the folders with the documents are reachable by the Gebo.ai server |
| **B** | Gebo.ai > Setup, or the configuration of the installation | Gebo.ai administrator | the folder is open to the data sources |
| **C** | Gebo.ai > Admin | Gebo.ai administrator | a data source in a knowledge base, published and verified in the chat |
| **D** | both | both | troubleshooting: symptom, cause, fix |

Conventions: **bold** marks the exact labels of buttons, menus and fields as they appear on screen; `monospaced text` marks values to type, addresses and commands; *italics* mark page titles.

## Overview

- Gebo.ai reads the files from the disks **its own server** sees, not from the computer of the person using the browser. There is no account, key or password to write in Gebo.ai: the operating system of the server decides what can be read.
- A folder must be **open to the data sources** before it can be chosen. Folders are opened in the Setup area (B.1) or in the configuration of the installation (B.2).
- Gebo.ai only reads the files. It writes nothing in these folders.
- The permissions the files have on the file server are not read: in Gebo.ai the administrator decides who reads the documents, on the knowledge base, the project and the data source (C.5).
- The folders ticked in a data source are **fixed when it is saved the first time**. To index more folders later add another data source in the same project (C.8).

> **Tip:** For a few files an administrator has at hand, a data source of uploaded files is simpler: no folder of the server is needed.

## Part A. On the server: make the folder reachable

### A.1 Gebo.ai installed directly on a server

1. Put the documents in a folder of the server, or mount the network share on the server with the tools of its operating system.
2. The operating system user running Gebo.ai needs the permission to read the folder, its sub-folders and the files, and to list the folders.
3. Write down the absolute path, for example `/srv/company-shares`.

### A.2 Gebo.ai installed with Docker

The container sees only the folders mounted in it. The image is prepared to read the documents from `/opt/gebo.ai/shares`, and the `docker-compose.yml` of Gebo.ai mounts there an empty volume, read-only. To give it a real folder of the server:

1. Open the `docker-compose.yml` of the installation and find, in the volumes of the service `gebo.ai`, the line:

```
- gebo-shares:/opt/gebo.ai/shares:ro
```

2. Replace it with the folder to read:

```
# Linux or macOS
- /srv/company-shares:/opt/gebo.ai/shares:ro
# Windows
- C:/Users/Public/Documents:/opt/gebo.ai/shares:ro
```

3. When the folders are in different places write a line for each, in place of that one:

```
- /srv/hr:/opt/gebo.ai/shares/hr:ro
- /mnt/quality:/opt/gebo.ai/shares/quality:ro
```

4. Apply the change from the folder of the `docker-compose.yml`. The container of Gebo.ai is created again: the people connected wait for it to start.

```
docker compose up -d gebo.ai
```

> **Note:** `:ro` mounts the folder read-only. Keep it: Gebo.ai has no need to write there.

### A.3 Check that Gebo.ai sees the files

With Docker, list the folder from inside the container:

```
docker compose exec gebo.ai ls -la /opt/gebo.ai/shares
```

The files and folders of the documents are listed. An empty list means that the folder mounted is another one, or that the network share was not mounted on the server when the container started.

## Part B. In Gebo.ai: open the folder to the data sources

Look first at what is already open: with the Docker installation the folder `/opt/gebo.ai/shares` is open from the start, as *Server shared document folder (/opt/gebo.ai/shares)*. When the documents are there, go straight to Part C.

### B.1 From the Setup area

1. Sign in to Gebo.ai (`http://localhost:12999`) with an **administrator** account.
2. Side menu **Setup**, tab **Enterprise integrations**, section **Shared filesystems paths setup**. The panel **Server shared filesystem paths** lists the folders open, with **Code**, **Description** and **Absolute path**.
3. Click **Add folder**. The dialog **Add a shared filesystem root path** opens.

| Field | Required | What to enter |
| --- | --- | --- |
| **Add a root folder of a shared filesystem** | yes | The folder, chosen in the tree of the disks of the Gebo.ai server. One folder at a time. |
| **Description** | yes | The name the folder has in the data sources, for example `Company file server` (max 120 characters). |

4. Click **Add folder** in the dialog. The folder appears in the list.

- A folder that contains one already open, or is inside it, is refused: open the parent folder only, and choose its sub-folders in the data sources.
- **Remove path** is enabled for the folders no data source uses and that do not come from the configuration of the installation.

> **Note:** When the section says *Turned off in the installation's configuration: ai.gebo.filesystem.allowFilesystemSharesUI*, the folders are opened only from the configuration (B.2). The Docker installation starts this way.

> **Security:** Opening a folder lets the administrators of Gebo.ai index everything below it. Open the folder of the documents, not a whole disk.

### B.2 From the configuration of the installation

Who installed Gebo.ai writes the folders in its `application.yml`, then restarts Gebo.ai:

```
ai.gebo.filesystem:
  allowFilesystemSharesUI: true
  shares:
    - absolutePath: /srv/company-shares
      description: Company file server
```

- `shares` lists the folders open, each with its `absolutePath` as the Gebo.ai server sees it (with Docker, the path inside the container) and its `description`. They cannot be removed from the Setup area.
- `allowFilesystemSharesUI` set to `true` lets the administrators open other folders from the Setup area, as in B.1.

## Part C. Add a data source to a knowledge base

In Gebo.ai the contents are organized as **knowledge bases**, which contain **projects** (also called items), which contain **data sources**. A data source says *which* folders are read, *how often* they are re-checked and *who* can read them in Gebo.ai.

### C.1 Open the knowledge bases

1. Side menu **Admin** (address `http://localhost:12999/ui/admin`).
2. Tab **Knowledge bases & projects**. The tree lists the knowledge bases; expand one with the arrow to see its projects.

#### If you need a new knowledge base or project

1. Click **New knowledge base**. In the tab **General infos** type the **Description**; the tab **Security access settings** says who can use the knowledge base. Click **Save**.
2. Next to the knowledge base click **+ Add item/project**, type the **Description** and click **Save**. The project appears under the knowledge base.

### C.2 Add the filesystem data source

1. Expand the knowledge base, find the project and click its **+Add data source** link.
2. In the menu choose **+filesystem** ("add shared filesystem data source").
3. The editor opens with the project already filled in.

### C.3 Fill in the data source

The editor has the buttons **Save**, **Publish!**, **Cancel** and **Delete**. Tab **Settings**:

| Field | Required | What to enter |
| --- | --- | --- |
| **Description** | yes | A name for the data source, shown in the knowledge base tree and in the citations (max 120 characters). |
| **Unique Code** | read-only | Generated when you save. |
| **Project** | yes | Already filled with the project whose +Add data source you clicked. |
| **Selected files or folders** | yes | The folders and files to index, chosen in the tree below. It is fixed at the first save. |
| **Open zip files** | no | Tick it to read also the files inside the zip files. |
| **Folders organization criteria** | no | A few sentences telling the AI how the folders are organized. The model reads it when it searches: good criteria give better answers. |
| **Contents updates checks schedule** | no | When Gebo.ai re-reads the folders to pick up new, changed and deleted files. See C.4. |
| **Sync on files modifications** | no | Tick it to follow the changes of the files between one publication and the next. See C.4. |
| **Contains personal data** | no | Tick it when the files hold personal data (GDPR/NIS2): the data flows of this source are then marked so in the compliance register. |

Example of organization criteria: "One folder per department; inside Quality, a folder per product line; files ending in -draft are not approved yet."

#### Choose the folders in the tree

Click the edit icon (pencil) of **Selected files or folders**. The dialog **Choose elements** shows the folders opened in Part B.

- Expand a folder with its arrow and tick the elements to index. **You can tick several** folders and files, also from different branches.
- Ticking a folder takes everything inside it, sub-folders included, and what will be added later.
- **Selected elements** lists what you ticked so far; the x on an element removes it.
- Click **OK** to copy the selection into the form, **Cancel** to discard it.

> **Important:** Tick every folder now. After the first **Save** the selection is shown and cannot be changed (C.8).

#### One data source or several

- Folders read by the same people, on the same schedule: one data source with all of them ticked.
- Folders read by different people: a data source for each group of readers, each with its own access list. A single data source has one list for all its folders.

### C.4 Keep the contents up to date

Two ways, which can be used together:

- **Contents updates checks schedule**: click **Edit schedule** and choose a preset (**Every hour**, **Nightly**, **Twice a day**, **Working days**, **Once a week**) or **Add a rule**. The times are in the time zone of the Gebo.ai server. A check reads only what changed. When nothing is chosen, the folders are read again only when the data source is published by hand.
- **Sync on files modifications**: once the data source is published, the files written, changed and removed are synchronized shortly after they change. Gebo.ai looks at the folders at intervals and hands the changes over together, so a new file takes some minutes to reach the chat.

### C.5 Decide who can read the contents in Gebo.ai

Open the tab **Security access settings** of the data source.

- **As the parent**: the data source follows the list of its project. This is the default.
- **Own list**: choose **Group**, **User** or **Everyone** in *Add*, pick the *Name*, click **Add to the list** and tick **Read** for each entry. With an empty list only the administrators reach the data source.
- A person reads a document when they can read the knowledge base **and** the document: a group added here must be among the readers of the knowledge base too.
- The list reaches the documents when the source is published.

### C.6 Save and publish

1. Click **Save**. The data source is stored and appears under the project in the tree. Nothing is read yet.
2. Click the data source in the tree to open it again, then click **Publish!**. A publication job starts: Gebo.ai reads the files, converts them to text and indexes them.
3. The **Publishing log** window follows the job: the tab **Processes stats** shows the documents received, processed, in error and discarded in each phase; the tab **Publication log** lists the messages.
4. Wait for the status **Processed completely**. Then expand the data source in the tree: the indexed files are listed under it.

The tab **Logs** of the data source keeps the history of its publications.

### C.7 Check the result in the chat

1. Side menu **Chat** > **Chat with knowledge base**.
2. Ask a question whose answer is only in the files you published. The answer cites them, and **Found docs** under it lists the documents used.
3. To check who reads what, ask the same question as a person of each group.

### C.8 Add folders, change or remove the data source

- **To add folders**: they cannot be added to a data source already saved. In the same project click **+Add data source** > **+filesystem** again, tick only the new folders, set the same access list and schedule, save and publish. The people see the contents of the two data sources together. Do not tick again the folders of the first one: their files would be indexed twice.
- **New files and sub-folders** inside a folder already ticked need no new data source: they are read at the next publication, scheduled check or synchronization.
- **To take a folder out**: create a data source with the right folders, publish it, then delete the old one.
- The description, the criteria, the schedule, the synchronization and the access list can be changed: open the data source from the tree, change them and **Save**; **Publish!** applies a new access list to the documents already indexed.
- **Delete** removes the data source with its documents from Gebo.ai. The files on the server stay as they are.

## Part D. Troubleshooting

| Symptom | Cause | Fix |
| --- | --- | --- |
| The tree of **Selected files or folders** is empty | No folder is open to the data sources. | Open it (Part B). |
| The folder is in the tree and has nothing inside | With Docker, the empty volume of the installation is still mounted; or the network share was not mounted when the container started. | Mount the real folder (A.2) and check it from inside the container (A.3). |
| A folder of my computer is not in the tree | The tree shows the disks of the Gebo.ai server. | Copy the files to a folder of the server, or use a data source of uploaded files. |
| **Add folder** is disabled | The Setup area may not open folders in this installation. | Write the folder in the configuration, or set `allowFilesystemSharesUI` to `true` (B.2). |
| Adding a folder answers *conflicts with existing* | It contains a folder already open, or is inside one. | Use the folder already open and choose its sub-folder in the data source. |
| **Remove path** is disabled | A data source uses the folder, or it comes from the configuration. | Delete the data sources that use it, or take it out of `application.yml`. |
| The edit icon of **Selected files or folders** does not change the folders | The data source is already saved: its folders are fixed. | Add another data source in the same project (C.8). |
| Some files are in error in the **Publication log** | The user running Gebo.ai cannot read them, or the file is damaged or protected by a password. | Correct the permissions on the server or replace the file, then publish again. |
| New files do not reach the chat | The data source has neither a schedule nor the synchronization, or it was never published. | Publish it, then choose how it is kept up to date (C.4). |
| A person does not find the documents | They read the data source and not its knowledge base, or the list was changed after the last publication. | Add their group to the readers of the knowledge base (C.5) and publish again. |

## URL references

| Page | Address |
| --- | --- |
| Gebo.ai Setup | `http://localhost:12999/ui/admin-setup` |
| Gebo.ai Admin, knowledge bases | `http://localhost:12999/ui/admin` |
| Docker: bind mounts | https://docs.docker.com/engine/storage/bind-mounts/ |
| Docker Compose: volumes of a service | https://docs.docker.com/reference/compose-file/services/#volumes |
