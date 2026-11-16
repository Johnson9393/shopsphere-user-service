{{- define "app.name" -}}
{{- .Chart.Name }}
{{- end }}

{{- define "app.dbEnv" -}}
- name: USER_DB_SSLMODE
  value: require
- name: USER_DB_HOST
  valueFrom:
    secretKeyRef:
      name: user-db
      key: host
- name: USER_DB_READ_HOST
  valueFrom:
    secretKeyRef:
      name: user-db
      key: reader
- name: USER_DB_PORT
  valueFrom:
    secretKeyRef:
      name: user-db
      key: port
- name: USER_DB_USER
  valueFrom:
    secretKeyRef:
      name: user-db
      key: username
- name: USER_DB_PASSWORD
  valueFrom:
    secretKeyRef:
      name: user-db
      key: password
- name: USER_DB_NAME
  valueFrom:
    secretKeyRef:
      name: user-db
      key: dbname
- name: JWT_SECRET
  valueFrom:
    secretKeyRef:
      name: user-application
      key: jwt
{{- end }}
