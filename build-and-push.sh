#!/bin/bash

# Build and Push Script for BDI Bridge Docker Images
# Usage: ./build-and-push.sh [OPTIONS]
# Options:
#   -t, --tag TAG        Specify image tag (default: latest)
#   -r, --registry REG   Specify registry URL (default: registry-ops.apps.openshift.exvention.co.th)
#   -n, --namespace NS   Specify namespace (default: bdi)
#   -b, --build-only     Only build, don't push
#   -p, --push-only      Only push, don't build
#   -o, --ops            Build ops version (Dockerfile.ops)
#   -l, --also-latest    Also tag as latest (when using custom tag)
#   -v, --verbose        Enable verbose output
#   -h, --help           Show this help message

set -e  # Exit on any error

# Default values
TAG="latest"
REGISTRY="registry-ops.apps.openshift.exvention.co.th"
NAMESPACE="bdi"
BUILD_ONLY=false
PUSH_ONLY=false
OPS_VERSION=false
VERBOSE=false
IMAGE_NAME="bdi-fund-api"
PLATFORM="linux/amd64"
ALSO_LATEST=false
DOCKER_USERNAME="king"

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Function to print colored output
print_status() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

print_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Function to show help
show_help() {
    cat << EOF
Build and Push Script for BDI Bridge Docker Images

Usage: $0 [OPTIONS]

Options:
    -t, --tag TAG        Specify image tag (default: latest)
    -r, --registry REG   Specify registry URL (default: registry-ops.apps.openshift.exvention.co.th)
    -n, --namespace NS   Specify namespace (default: bdi)
    -b, --build-only     Only build, don't push
    -p, --push-only      Only push, don't build
    -o, --ops            Build ops version (Dockerfile.ops)
    -v, --verbose        Enable verbose output
    -h, --help           Show this help message

Examples:
    $0                           # Build and push latest tag
    $0 -t v1.2.3               # Build and push with specific tag
    $0 -t v1.2.3 -l            # Build and push with tag + also as latest
    $0 -o -t ops-v1.0.0 -l     # Build ops version with tag + also as latest
    $0 -b -t test              # Only build with test tag
    $0 -p -t latest            # Only push latest tag
    $0 -v -t debug             # Verbose build and push

EOF
}

# Function to parse command line arguments
parse_args() {
    while [[ $# -gt 0 ]]; do
        case $1 in
            -t|--tag)
                TAG="$2"
                shift 2
                ;;
            -r|--registry)
                REGISTRY="$2"
                shift 2
                ;;
            -n|--namespace)
                NAMESPACE="$2"
                shift 2
                ;;
            -b|--build-only)
                BUILD_ONLY=true
                shift
                ;;
            -p|--push-only)
                PUSH_ONLY=true
                shift
                ;;
            -o|--ops)
                OPS_VERSION=true
                shift
                ;;
            -l|--also-latest)
                ALSO_LATEST=true
                shift
                ;;
            -v|--verbose)
                VERBOSE=true
                shift
                ;;
            -h|--help)
                show_help
                exit 0
                ;;
            *)
                print_error "Unknown option: $1"
                show_help
                exit 1
                ;;
        esac
    done
}

# Function to check prerequisites
check_prerequisites() {
    print_status "Checking prerequisites..."
    
    # Check if Docker is installed and running
    if ! command -v docker &> /dev/null; then
        print_error "Docker is not installed or not in PATH"
        exit 1
    fi
    
    if ! docker info &> /dev/null; then
        print_error "Docker daemon is not running"
        exit 1
    fi
    
    # Verify Dockerfile exists
    if [[ ! -f "Dockerfile" ]]; then
        print_error "Dockerfile not found in current directory"
        exit 1
    fi
    
    print_success "Prerequisites check passed"
}

# Function to build Docker image
build_image() {
    local dockerfile="Dockerfile"
    
    local full_image_name="$REGISTRY/$NAMESPACE/$IMAGE_NAME:$TAG"
    
    print_status "Building image: $full_image_name"
    print_status "Build context: .. (parent directory)"
    print_status "Dockerfile: $dockerfile"
    
    local build_args=""
    if [[ "$VERBOSE" == true ]]; then
        build_args="--progress=plain"
    fi
    
    if docker build $build_args \
        --file "$dockerfile" \
        --tag "$full_image_name" \
        --platform "$PLATFORM" \
        "."; then
        print_success "Image built successfully: $full_image_name"
        
        # If also-latest is enabled and we're not already building latest
        if [[ "$ALSO_LATEST" == true ]] && [[ "$TAG" != "latest" ]]; then
            local latest_image_name="$REGISTRY/$NAMESPACE/$IMAGE_NAME:latest"
            print_status "Also tagging as latest: $latest_image_name"
            docker tag "$full_image_name" "$latest_image_name"
            print_success "Tagged as latest successfully"
        fi
    else
        print_error "Failed to build image"
        exit 1
    fi
}

# Function to push Docker image
push_image() {
    local full_image_name="$REGISTRY/$NAMESPACE/$IMAGE_NAME:$TAG"
    
    print_status "Pushing image: $full_image_name"
    
    # Check if user is logged in to registry
    if ! docker images | grep -q "$REGISTRY/$NAMESPACE/$IMAGE_NAME"; then
        print_warning "Image not found locally. Make sure to build first or login to registry."
        print_status "Attempting to login to registry..."
        docker login --username "$DOCKER_USERNAME" "$REGISTRY" || {
            print_error "Failed to login to registry. Please run: docker login --username "$DOCKER_USERNAME" $REGISTRY"
            exit 1
        }
    fi
    
    # Push the main tag
    if docker push "$full_image_name"; then
        print_success "Image pushed successfully: $full_image_name"
    else
        print_error "Failed to push image"
        exit 1
    fi
    
    # If also-latest is enabled and we're not already pushing latest
    if [[ "$ALSO_LATEST" == true ]] && [[ "$TAG" != "latest" ]]; then
        local latest_image_name="$REGISTRY/$NAMESPACE/$IMAGE_NAME:latest"
        print_status "Pushing latest tag: $latest_image_name"
        if docker push "$latest_image_name"; then
            print_success "Latest tag pushed successfully"
        else
            print_error "Failed to push latest tag"
            exit 1
        fi
    fi
}

# Function to login to registry
login_registry() {
    print_status "Logging in to registry: $REGISTRY"
    if docker login --username "$DOCKER_USERNAME" "$REGISTRY"; then
        print_success "Successfully logged in to registry"
    else
        print_error "Failed to login to registry"
        exit 1
    fi
}

# Function to show build summary
show_summary() {
    local full_image_name="$REGISTRY/$NAMESPACE/$IMAGE_NAME:$TAG"
    
    echo
    print_status "Build Summary:"
    echo "  Registry: $REGISTRY"
    echo "  Namespace: $NAMESPACE"
    echo "  Image: $IMAGE_NAME"
    echo "  Tag: $TAG"
    echo "  Full Image Name: $full_image_name"
    if [[ "$ALSO_LATEST" == true ]] && [[ "$TAG" != "latest" ]]; then
        echo "  Also Latest: Yes"
    fi
    echo "  Version: $([ "$OPS_VERSION" == true ] && echo "OPS" || echo "Standard")"
    echo "  Platform: $PLATFORM"
    echo
}

# Main execution
main() {
    print_status "Starting BDI Bridge Docker build and push process..."

    print_status $(pwd)

    
    # Parse command line arguments
    parse_args "$@"
    
    # Show summary
    show_summary
    
    # Check prerequisites
    check_prerequisites
    
    # Login to registry if not build-only
    if [[ "$BUILD_ONLY" != true ]]; then
        login_registry
    fi
    
    # Build image if not push-only
    if [[ "$PUSH_ONLY" != true ]]; then
        build_image
    fi
    
    # Push image if not build-only
    if [[ "$BUILD_ONLY" != true ]]; then
        push_image
    fi
    
    print_success "Process completed successfully!"
}

# Run main function with all arguments
main "$@" 