# Seeds the test Redmine of docker-compose.yml, run with rails runner inside the
# container by seed.sh. The same contents as RedmineIngestionIntegrationTest:
# the projects "Gebo demo" (with the subproject "Gebo demo subproject") and
# "Gebo secret", issues with a public and a private note and an attachment,
# a wiki of three pages with an attachment, a project file.
# Prints ADMIN_KEY=<the admin's API key> and READER_KEY=<the API key of
# "reader", a member of Gebo demo only, who may not read private notes>.
require 'net/http'
require 'json'

Redmine::DefaultData::Loader.load('en') unless Tracker.exists?
Setting.rest_api_enabled = '1'
admin = User.find_by_login('admin')
admin.must_change_passwd = false
admin.save!
KEY = admin.api_key
BASE = URI('http://localhost:3000')

def call(method, path, body = nil, content_type = 'application/json')
  request = Net::HTTP.const_get(method.capitalize).new(path)
  request['X-Redmine-API-Key'] = KEY
  request['Content-Type'] = content_type
  request.body = body.is_a?(String) ? body : body.to_json if body
  response = Net::HTTP.start(BASE.host, BASE.port) { |http| http.request(request) }
  raise "#{method} #{path} answered #{response.code}: #{response.body}" unless response.code.to_i < 300
  response.body.to_s.strip.empty? ? nil : JSON.parse(response.body)
end

def upload(name, text)
  token = call('POST', "/uploads.json?filename=#{URI.encode_www_form_component(name)}", text,
               'application/octet-stream')['upload']['token']
  { token: token, filename: name, content_type: 'text/plain' }
end

def project(identifier, name, parent = nil)
  return Project.find_by(identifier: identifier).id if Project.exists?(identifier: identifier)

  body = { name: name, identifier: identifier, is_public: false,
           enabled_module_names: %w[issue_tracking wiki files], tracker_ids: [1, 2, 3] }
  body[:parent_id] = parent if parent
  call('POST', '/projects.json', project: body)['project']['id']
end

def issue(project, tracker, subject, description, parent: nil, uploads: nil, status: nil)
  body = { project_id: project, tracker_id: tracker, subject: subject, description: description }
  body[:parent_issue_id] = parent if parent
  body[:uploads] = uploads if uploads
  id = call('POST', '/issues.json', issue: body)['issue']['id']
  call('PUT', "/issues/#{id}.json", issue: { status_id: status }) if status
  id
end

def wiki(project, title, text, parent: nil, uploads: nil)
  page = { text: text }
  page[:parent_title] = parent if parent
  page[:uploads] = uploads if uploads
  call('PUT', "/projects/#{project}/wiki/#{title}.json", wiki_page: page)
end

if Issue.exists?
  puts 'SEEDED=already'
else
  demo = project('gebo-demo', 'Gebo demo')
  sub = project('gebo-demo-sub', 'Gebo demo subproject', demo)
  project('gebo-secret', 'Gebo secret')
  crash = issue(demo, 1, 'Crash on save when the title contains a slash',
                "Saving a document whose title contains '/' throws a NullPointerException in the exporter.",
                uploads: [upload('crash-log.txt', "java.lang.NullPointerException at Exporter.save(Exporter.java:42)\n")])
  call('PUT', "/issues/#{crash}.json",
       issue: { notes: "Reproduced on 6.0 with the title 'Q1/Q2 report'." })
  call('PUT', "/issues/#{crash}.json",
       issue: { notes: 'Private: the customer is Acme, do not tell other customers.', private_notes: true })
  issue(demo, 2, 'Add a regression test for slashes in titles',
        "Cover titles with '/', '\\' and ':' in the exporter test suite.", parent: crash)
  issue(demo, 2, 'Export issues to PDF', 'Users want a PDF export of the issue list.', status: 5)
  issue(sub, 3, 'Question about the subproject setup', 'How do we share the wiki with the parent project?')
  issue(Project.find_by!(identifier: 'gebo-secret').id, 1, 'Secret bug outside the data source',
        'Nobody outside the secret project may read this.')
  wiki('gebo-demo', 'Wiki', "h1. Gebo demo\n\nStart page of the demo project. See [[Install_guide]].")
  wiki('gebo-demo', 'Install_guide', "h1. Install guide\n\nRun the installer, then configure the mail server.",
       parent: 'Wiki', uploads: [upload('install-checklist.txt', "1. download\n2. install\n3. configure mail\n")])
  wiki('gebo-demo', 'Linux_setup', "h1. Linux setup\n\nUse the tarball and systemd unit.", parent: 'Install_guide')
  file = upload('release-notes.txt', "Release 1.0: first public release with the PDF export.\n")
  file.delete(:content_type)
  call('POST', '/projects/gebo-demo/files.json', file: file.merge(description: 'Release notes of version 1.0'))
  puts 'SEEDED=now'
end

# a member of Gebo demo only, with the default Reporter role: no private notes
reader = User.find_by_login('reader') || User.new(firstname: 'Rita', lastname: 'Reader', mail: 'reader@example.com')
if reader.new_record?
  reader.login = 'reader'
  reader.password = reader.password_confirmation = SecureRandom.hex(12)
  reader.save!
  Member.create!(principal: reader, project: Project.find_by!(identifier: 'gebo-demo'),
                 roles: [Role.find_by!(name: 'Reporter')])
end
puts "ADMIN_KEY=#{KEY}"
puts "READER_KEY=#{reader.api_key}"
