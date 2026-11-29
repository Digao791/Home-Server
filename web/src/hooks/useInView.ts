import { useEffect, useRef, useState } from 'react';

export function useInView<T extends HTMLElement>() {

    const ref = useRef<T>(null);

    const [isVisible, setIsVisible] =
        useState(false);

    useEffect(() => {

        const element = ref.current;

        if (!element) {
            return;
        }

        if (!('IntersectionObserver' in window)) {

            setIsVisible(true);

            return;
        }

        const observer = new IntersectionObserver(

            entries => {

                if (entries.some(
                    entry => entry.isIntersecting
                )) {

                    setIsVisible(true);

                    observer.disconnect();
                }
            },

            {
                rootMargin: '100px'
            }
        );

        observer.observe(element);

        return () => observer.disconnect();

    }, []);

    return {
        ref,
        isVisible
    };
}