FROM golang:1.22 AS builder
WORKDIR /src
COPY . .
ARG VERSION=dev
ARG TARGETOS=linux
ARG TARGETARCH=amd64
RUN CGO_ENABLED=0 GOOS=$TARGETOS GOARCH=$TARGETARCH go build -ldflags "-X main.version=$VERSION" -o /kbot .

FROM gcr.io/distroless/static:nonroot
COPY --from=builder /kbot /kbot
ENTRYPOINT ["/kbot"]
