{{- define "app.name" -}}
{{- .Chart.Name }}
{{- end }}

{{- define "app.runtimeEnv" -}}
- name: SERVER_PORT
  value: "8002"
- name: AWS_REGION
  value: {{ .Values.awsRegion | default "us-east-1" | quote }}
- name: DB_HOST
  valueFrom:
    secretKeyRef:
      name: user-db
      key: host
- name: DB_PORT
  valueFrom:
    secretKeyRef:
      name: user-db
      key: port
- name: DB_USER
  valueFrom:
    secretKeyRef:
      name: user-db
      key: username
- name: DB_PASSWORD
  valueFrom:
    secretKeyRef:
      name: user-db
      key: password
- name: DB_NAME
  valueFrom:
    secretKeyRef:
      name: user-db
      key: dbname
- name: COGNITO_ENABLED
  value: "true"
- name: COGNITO_USER_POOL_ID
  valueFrom:
    secretKeyRef:
      name: cognito
      key: user_pool_id
- name: COGNITO_CLIENT_ID
  valueFrom:
    secretKeyRef:
      name: cognito
      key: client_id
- name: COGNITO_ISSUER
  valueFrom:
    secretKeyRef:
      name: cognito
      key: issuer

- name: OTEL_SERVICE_NAME
  value: {{ .Chart.Name | quote }}
- name: OTEL_EXPORTER_OTLP_ENDPOINT
  value: http://adot-collector.kube-system.svc.cluster.local:4318
- name: OTEL_EXPORTER_OTLP_PROTOCOL
  value: http/protobuf
- name: OTEL_TRACES_EXPORTER
  value: otlp
- name: OTEL_METRICS_EXPORTER
  value: none
- name: OTEL_LOGS_EXPORTER
  value: none
- name: OTEL_PROPAGATORS
  value: tracecontext,baggage

{{- end }}
