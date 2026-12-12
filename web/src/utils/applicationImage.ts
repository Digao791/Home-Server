const WEB_IMAGE = /-web:[^/]+$/;

export function projectFromImage(image: string): string {
    const lastSegment = image.split('/').pop() ?? image; // "finance-system-web:latest"
    const name = lastSegment.split(':')[0];              // "finance-system-web"
    return name.replace(/-(web|api)$/, '');              // "finance-system"
}

export function urlFromImage(image: string): string {
    return `https://${projectFromImage(image)}.local`;
}

export function isWebImage(tag: string): boolean {
    return WEB_IMAGE.test(tag);
}