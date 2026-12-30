REGISTRY ?= ghcr.io
REPOSITORY ?= zero23-eu/kbot-task
VERSION ?= v1.0.0-$(shell git rev-parse --short HEAD)
TARGETOS ?= linux
TARGETARCH ?= amd64
IMAGE = $(REGISTRY)/$(REPOSITORY):$(VERSION)-$(TARGETOS)-$(TARGETARCH)

format:
	gofmt -s -w ./
test:
	go vet ./...
build:
	CGO_ENABLED=0 GOOS=$(TARGETOS) GOARCH=$(TARGETARCH) go build -ldflags "-X main.version=$(VERSION)" -o kbot .
image:
	docker build --build-arg VERSION=$(VERSION) --build-arg TARGETOS=$(TARGETOS) --build-arg TARGETARCH=$(TARGETARCH) -t $(IMAGE) .
push:
	docker push $(IMAGE)
clean:
	rm -f kbot
