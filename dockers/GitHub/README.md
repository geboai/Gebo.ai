# GitHub test stack

A second, independent Gebo.ai monolith in Docker, for testing a branch image (first
of all the GitHub integration) next to the development stack of
`dockers/docker-compose-deploy` (`gebo-monolith` on http://localhost:12999) without
touching it: own project name (`gebo-github`), own volumes and network, own image
tag, every port moved. Commands below run from the repository root.

| Service    | Address                         |
|------------|---------------------------------|
| gebo.ai    | http://localhost:13999          |
| mongo      | 127.0.0.1:27217 (mongoroot / mongopwd) |
| qdrant     | 127.0.0.1:6533 / 6534           |
| neo4j      | 127.0.0.1:7574 / 7887           |
| opensearch | 127.0.0.1:9220 / 9620           |

## 1. Build the image

Check out the branch to test, then (Windows cmd or PowerShell, or bash):

```
dockers\GitHub\build-image.bat                rem -> geboai/gebo.ai:github-address
dockers\GitHub\build-image.bat my-branch      rem -> geboai/gebo.ai:my-branch
bash dockers/GitHub/build-image.sh [tag]
```

It builds this checkout with the full upstream build (`-am`, with the UI) and
builds the image from a private copy of `dockers/gebo.ai`. It writes only the tag
you give it: `geboai/gebo.ai:latest`, which the development stack runs, stays as it
is (`dockers/gebo.ai/create-image.bat` would overwrite it). Don't run it while
another Maven build is running.

## 2. Start, stop, remove

```
docker compose -f dockers/GitHub/docker-compose.yml up -d            # first start: about a minute
docker compose -f dockers/GitHub/docker-compose.yml logs -f gebo.ai  # ready at "Started Main in"
docker compose -f dockers/GitHub/docker-compose.yml down             # stop, keep the data
docker compose -f dockers/GitHub/docker-compose.yml down -v          # delete this stack's volumes (gebo-github_*) only
```

To run another tag, set `GEBO_TAG` first (cmd `set GEBO_TAG=my-branch`, PowerShell
`$env:GEBO_TAG="my-branch"`, bash `export GEBO_TAG=my-branch`).

The stack has `restart: "no"`: it doesn't come back on its own when Docker
Desktop restarts. Both stacks together need about 12 GB of the Docker VM.

## 3. First use

Open http://localhost:13999. The setup page asks for the admin e-mail, the
language and a password. Use a different browser profile or a private window if
the development stack is open at the same time: both run on localhost and the
login token of one confuses the other.

## 4. Checklist: GitHub systems from an address (branch feature/github-address-setup)

No LLM is needed for these checks. Use a GitHub token only for the "with
credentials" cases.

Setup > GitHub integration > "+ GitHub system":

1. Type `https://github.com/torvalds/linux` and leave the field. "Checking…" shows,
   then: server github.com, owner "user torvalds (Linus Torvalds)", public
   repositories, repository linux (public). The description becomes "GitHub torvalds".
2. Choose "Public access" and Create. The system `github-torvalds` is created with
   the address `https://github.com/torvalds`.
3. Create a second system on the same owner: the save warns "Owner already read".
4. Wrong addresses: `https://github.com/settings/tokens` ("Not a GitHub address"),
   an owner that doesn't exist ("Unknown owner"), `https://github.com/torvalds/nope`
   ("Repository not found").
5. With credentials: type a token (or choose a stored identity) for an
   organization you belong to. The panel shows the private repositories the token
   reads and who it reads as. A read-only token of a member who isn't the owner
   is accepted.
6. Without a token or identity, "With credentials" can't be created.

Admin > the system you created > edit:

7. The address shows instead of base URI and owners. Change it and leave the
   field: the check runs again. "Test connection" reports the address recognized.

Knowledge base > project > "+github" data source:

8. In "Add a repository from its address" paste
   `https://github.com/torvalds/linux` and press Add (or Enter): the system that
   reads torvalds is chosen, the panel shows, the chip "linux" appears among the
   selected contents and the field empties. Open the tree: only the owner
   torvalds, with linux ticked.
9. Paste `https://github.com/microsoft/vscode`: warning "No GitHub system reads
   microsoft on https://github.com: create one…". The + of the GitHub system field
   opens a new system with the address `https://github.com/microsoft` already
   filled in.
10. Save and publish a SMALL repository, not linux (its sources are a clone of
    several GB): create a public system from `https://github.com/octocat`, add
    `https://github.com/octocat/Hello-World` to a data source, save and publish.
    The job reads only that repository.

Older systems (base URI + owners, created before the branch) keep working as
before: their editor still shows base URI and owners.
