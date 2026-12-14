#import "SurfaceApplePlugin.h"
#import <ContactsUI/ContactsUI.h>

@interface SurfaceContacts : NSObject <CNContactPickerDelegate, CNContactViewControllerDelegate>
@property(nonatomic, copy) SurfaceCompletion pending;
@end

@implementation SurfaceContacts
- (void)contactPickerDidCancel:(CNContactPickerViewController *)picker {
    self.pending(nil, nil);
    self.pending = nil;
}
- (void)contactPicker:(CNContactPickerViewController *)picker didSelectContactProperty:(CNContactProperty *)property {
    NSString *name = [CNContactFormatter stringFromContact:property.contact style:CNContactFormatterStyleFullName];
    CNPhoneNumber *phone = property.value;
    self.pending(@{@"name":name ?: @"", @"phone":phone.stringValue ?: @""}, nil);
    self.pending = nil;
}
- (void)contactViewController:(CNContactViewController *)controller didCompleteWithContact:(CNContact *)contact {
    [controller dismissViewControllerAnimated:YES completion:^{
        if (self.pending) self.pending(contact ? @"saved" : @"unconfirmed", nil);
        self.pending = nil;
    }];
}
@end

SURFACE_APPLE_PLUGIN(contacts, ^(NSString *op, NSDictionary *args, SurfaceCompletion done) {
    static SurfaceContacts *delegate;
    UIViewController *host = surface_apple_presenter();
    if (!host || delegate.pending) { done(nil, @"Contact UI unavailable"); return; }
    if (!delegate) delegate = [SurfaceContacts new];
    if ([op isEqualToString:@"pick"]) {
        CNContactPickerViewController *picker = [CNContactPickerViewController new];
        picker.displayedPropertyKeys = @[CNContactPhoneNumbersKey];
        picker.predicateForEnablingContact = [NSPredicate predicateWithFormat:@"phoneNumbers.@count > 0"];
        picker.predicateForSelectionOfContact = [NSPredicate predicateWithValue:NO];
        picker.predicateForSelectionOfProperty = [NSPredicate predicateWithFormat:@"key == %@", CNContactPhoneNumbersKey];
        picker.delegate = delegate;
        delegate.pending = done;
        [host presentViewController:picker animated:YES completion:nil];
        return;
    }
    if (![op isEqualToString:@"add"] || ![args[@"name"] isKindOfClass:NSString.class] ||
        ![args[@"phone"] isKindOfClass:NSString.class] || ![args[@"email"] isKindOfClass:NSString.class] ||
        ![args[@"waitForResult"] isKindOfClass:NSNumber.class]) { done(nil, @"Invalid contact"); return; }
    CNMutableContact *entry = [CNMutableContact new];
    entry.givenName = args[@"name"];
    entry.phoneNumbers = @[[CNLabeledValue labeledValueWithLabel:CNLabelPhoneNumberMobile
        value:[CNPhoneNumber phoneNumberWithStringValue:args[@"phone"]]]];
    if ([args[@"email"] length]) entry.emailAddresses = @[[CNLabeledValue labeledValueWithLabel:CNLabelHome value:args[@"email"]]];
    CNContactViewController *editor = [CNContactViewController viewControllerForNewContact:entry];
    editor.delegate = delegate;
    UINavigationController *nav = [[UINavigationController alloc] initWithRootViewController:editor];
    nav.modalInPresentation = YES;
    BOOL wait = [args[@"waitForResult"] boolValue];
    if (wait) delegate.pending = done;
    [host presentViewController:nav animated:YES completion:^{ if (!wait) done(@YES, nil); }];
})
